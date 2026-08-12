package it.mauriziopinotti.notizy.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class NotifizyWidget4x4 : NotifizyWidget()

class NotifizyWidgetReceiver4x4 : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NotifizyWidget4x4()
}
