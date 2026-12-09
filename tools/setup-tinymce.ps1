# Run from PowerShell on Windows with Node.js/npm installed.
# Copies pinned, official npm releases into Spring Boot's static resources.
# These files must be committed along with the Java/FTLH changes.
$ErrorActionPreference = "Stop"

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$vendorBase = Join-Path $repoRoot "src/main/resources/static/js/vendor"
$destination = Join-Path $vendorBase "tinymce"
$temp = Join-Path ([System.IO.Path]::GetTempPath()) ("brain-ecology-tinymce-" + [guid]::NewGuid().ToString("N"))
$stage = Join-Path $vendorBase ("tinymce-stage-" + [guid]::NewGuid().ToString("N"))

try {
    if (-not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) {
        throw "Node.js/npm not found. Install Node.js on your workstation to vendor TinyMCE."
    }

    New-Item -ItemType Directory -Force -Path $temp, $stage | Out-Null
    & npm.cmd install --prefix $temp --no-save --package-lock=false --ignore-scripts --no-audit --no-fund "tinymce@7.9.1" "tinymce-i18n@26.11.2"
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to install pinned TinyMCE packages."
    }

    $tinymce = Join-Path $temp "node_modules/tinymce"
    $i18n = Join-Path $temp "node_modules/tinymce-i18n"
    # Some tinymce-i18n releases contain ru.js but not ru.min.js.
    # Use either source, but keep a stable local filename for the app.
    $languageFile = @(
        (Join-Path $i18n "langs7/ru.min.js"),
        (Join-Path $i18n "langs7/ru.js")
    ) | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
    if (-not $languageFile) {
        throw "Russian TinyMCE 7 language file not found under tinymce-i18n/langs7"
    }
    foreach ($required in @((Join-Path $tinymce "tinymce.min.js"), $languageFile)) {
        if (-not (Test-Path -LiteralPath $required -PathType Leaf)) {
            throw "Required package asset missing: $required"
        }
    }

    Copy-Item -LiteralPath (Join-Path $tinymce "tinymce.min.js") -Destination $stage
    foreach ($folder in @("themes", "models", "icons", "skins")) {
        Copy-Item -LiteralPath (Join-Path $tinymce $folder) -Destination $stage -Recurse -Force
    }

    $pluginDest = Join-Path $stage "plugins"
    New-Item -ItemType Directory -Force -Path $pluginDest | Out-Null
    foreach ($plugin in @("lists", "link", "image", "table", "code", "fullscreen")) {
        $source = Join-Path (Join-Path $tinymce "plugins") $plugin
        if (-not (Test-Path -LiteralPath $source -PathType Container)) {
            throw "TinyMCE plugin not found: $plugin"
        }
        Copy-Item -LiteralPath $source -Destination $pluginDest -Recurse -Force
    }

    $langsDest = Join-Path $stage "langs"
    New-Item -ItemType Directory -Force -Path $langsDest | Out-Null
    Copy-Item -LiteralPath $languageFile -Destination (Join-Path $langsDest "ru.js")

    $licensesDest = Join-Path $stage "licenses"
    New-Item -ItemType Directory -Force -Path $licensesDest | Out-Null
    $licenseSources = @(
        @{ Path = $tinymce; Prefix = "tinymce" },
        @{ Path = $i18n; Prefix = "tinymce-i18n" }
    )
    foreach ($entry in $licenseSources) {
        Get-ChildItem -LiteralPath $entry.Path -File |
          Where-Object { $_.Name -match '^(LICENSE|LICENCE)(\.|$)' } |
          ForEach-Object {
            Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $licensesDest ($entry.Prefix + "_" + $_.Name))
          }
    }

    # Do not replace a working vendor tree until all downloads and copies succeed.
    if (Test-Path -LiteralPath $destination) {
        Remove-Item -LiteralPath $destination -Recurse -Force
    }
    Move-Item -LiteralPath $stage -Destination $destination

    Write-Host "Pinned TinyMCE 7.9.1 with Russian language 26.11.2 installed locally."
    Write-Host "Next: git add src/main/resources/static/js/vendor/tinymce"
}
finally {
    if (Test-Path -LiteralPath $temp) { Remove-Item -LiteralPath $temp -Recurse -Force }
    if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force }
}
