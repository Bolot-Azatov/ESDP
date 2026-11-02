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
