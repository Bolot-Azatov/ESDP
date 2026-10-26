<#function date value>
    <#return value.dayOfMonth?string("00") + "." + value.monthValue?string("00") + "." + value.year?c>
</#function>

<#function dateTime value>
    <#return date(value) + " " + value.hour?string("00") + ":" + value.minute?string("00")>
</#function>
