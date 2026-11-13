(() => {
    const iframe = document.getElementById("lesson-video-player");
    if (!iframe) {
        return;
    }

    let source;
    try {
        source = new URL(iframe.getAttribute("src"), window.location.href);
    } catch {
        return;
    }

    const hostname = source.hostname.toLowerCase().replace(/^www\./, "");
    let videoId = null;

    if (hostname === "youtu.be") {
        videoId = source.pathname.split("/")[1];
    } else if (["youtube.com", "m.youtube.com", "youtube-nocookie.com"].includes(hostname)) {
        const parts = source.pathname.split("/").filter(Boolean);
        if (parts[0] === "embed" || parts[0] === "shorts" || parts[0] === "live") {
            videoId = parts[1];
        } else if (parts[0] === "watch") {
            videoId = source.searchParams.get("v");
        }
    }

    if (!videoId || !/^[a-zA-Z0-9_-]{11}$/.test(videoId)) {
        return;
    }

    const rawSeconds = Number.parseInt(iframe.dataset.positionSeconds || "0", 10);
    const initialSeconds = Number.isSafeInteger(rawSeconds) && rawSeconds > 0 ? rawSeconds : 0;
    const base = hostname === "youtube-nocookie.com"
        ? "https://www.youtube-nocookie.com"
        : "https://www.youtube.com";
    const embedUrl = new URL(`${base}/embed/${videoId}`);
    embedUrl.searchParams.set("enablejsapi", "1");
    embedUrl.searchParams.set("origin", window.location.origin);
    embedUrl.searchParams.set("playsinline", "1");

    if (initialSeconds > 0) {
        embedUrl.searchParams.set("start", String(initialSeconds));
    }

    iframe.src = embedUrl.toString();

    let player = null;
    let playing = false;
    let saving = false;
    let pendingSeconds = null;
    let lastSavedSeconds = initialSeconds;

    const sendPosition = async () => {
        if (saving) {
            return;
        }

        saving = true;
        while (pendingSeconds !== null) {
            const seconds = pendingSeconds;
            pendingSeconds = null;

            if (seconds === lastSavedSeconds) {
                continue;
            }

            const body = new URLSearchParams();
            body.set("seconds", String(seconds));

            if (iframe.dataset.csrfName && iframe.dataset.csrfToken) {
                body.set(iframe.dataset.csrfName, iframe.dataset.csrfToken);
            }

            try {
                const response = await fetch(iframe.dataset.positionUrl, {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {"Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
                    body: body.toString(),
                    keepalive: true
                });
                if (response.ok) {
                    lastSavedSeconds = seconds;
                }
            } catch {
            }
        }
        saving = false;
    };

    const queuePosition = () => {
        if (!player || typeof player.getCurrentTime !== "function") {
            return;
        }
        const current = player.getCurrentTime();
        if (!Number.isFinite(current) || current < 0) {
            return;
        }
        pendingSeconds = Math.floor(current);
        void sendPosition();
    };

    window.onYouTubeIframeAPIReady = () => {
        player = new YT.Player("lesson-video-player", {
            events: {
                onReady: event => {
                    if (initialSeconds > 0) {
                        event.target.seekTo(initialSeconds, true);
                        event.target.pauseVideo();
                    }
                },
                onStateChange: event => {
                    playing = event.data === YT.PlayerState.PLAYING;
                    if (event.data === YT.PlayerState.PAUSED || event.data === YT.PlayerState.ENDED) {
                        queuePosition();
                    }
                }
            }
        });
    };

    setInterval(() => {
        if (playing) {
            queuePosition();
        }
    }, 10000);

    window.addEventListener("pagehide", queuePosition);
    document.addEventListener("visibilitychange", () => {
        if (document.hidden && playing) {
            queuePosition();
        }
    });

    const script = document.createElement("script");
    script.src = "https://www.youtube.com/iframe_api";
    script.async = true;
    document.head.appendChild(script);
})();