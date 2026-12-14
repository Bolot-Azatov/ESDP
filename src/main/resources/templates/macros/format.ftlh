<#function date value>
    <#return value.dayOfMonth?string("00") + "." + value.monthValue?string("00") + "." + value.year?c>
</#function>

<#function dateTime value>
    <#return date(value) + " " + value.hour?string("00") + ":" + value.minute?string("00")>
</#function>

<#-- Русские названия значений enum: ${f.ruLabel(item.itemType)}. Неизвестное значение выводится как есть. -->
<#assign ruLabels = {
    "INTRODUCTION": "Введение",
    "THEORY": "Теория",
    "PRACTICE": "Практика",
    "NEURO_RITUAL": "Нейроритуал",
    "NEURO_TRAINING": "Нейротренировка",
    "DIAGNOSTIC": "Диагностика",
    "MATERIAL_PDF": "Материал (PDF)",
    "CONTROL": "Контроль знаний",
    "FEEDBACK": "Обратная связь",
    "COMPLETION": "Завершение",

    "SUBMITTED": "На проверке",
    "REVISION_NEEDED": "На доработку",
    "APPROVED": "Принято",
    "REJECTED": "Отклонено",

    "PURCHASE": "Покупка",
    "CORPORATE": "Корпоративный",
    "GIFT": "Подарок",
    "MANUAL": "Вручную",

    "ACTIVE": "Активен",
    "EXPIRED": "Истёк",
    "BLOCKED": "Заблокирован",

    "PENDING": "Ожидает оплаты",
    "PAID": "Оплачен",
    "CANCELLED": "Отменён",
    "REFUNDED": "Возврат",
    "CREATED": "Создан",
    "ACCESS_GRANTED": "Доступ выдан",

    "OPEN": "Открыт",
    "WAITING_CURATOR": "Ждёт ответа",
    "ANSWERED": "Отвечено",
    "CLOSED": "Закрыт"
}>

<#function ruLabel value>
    <#local key = value?string>
    <#return ruLabels[key]!key>
</#function>

<#function label value>
    <#local key = value?string>
    <#return springMacroRequestContext.getMessage("enum." + key, ruLabels[key]!key)>
</#function>

<#function pluralForm n>
    <#local d10 = n % 10>
    <#local d100 = n % 100>
    <#if d10 == 1 && d100 != 11>
        <#return "one">
    </#if>
    <#if d10 gte 2 && d10 lte 4 && (d100 lt 12 || d100 gt 14)>
        <#return "few">
    </#if>
    <#return "many">
</#function>

<#function counted n key>
    <#return n?c + " " + springMacroRequestContext.getMessage(key + "." + pluralForm(n))>
</#function>

<#function modulesLabel n>
    <#return counted(n, "catalog.card.modules")>
</#function>

<#function dayMonth value>
    <#local month = springMacroRequestContext.getMessage("date.month." + value.monthValue?c)>
    <#return springMacroRequestContext.getMessage("date.dayMonth", [value.dayOfMonth?c, month])>
</#function>

<#function money amount currency>
    <#return amount?string("#,##0.##") + " " + springMacroRequestContext.getMessage("currency." + currency, currency)>
</#function>
