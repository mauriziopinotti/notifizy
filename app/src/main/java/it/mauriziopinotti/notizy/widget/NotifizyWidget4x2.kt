package it.mauriziopinotti.notizy.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class NotifizyWidget4x2 : NotifizyWidget()

class NotifizyWidgetReceiver4x2 : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NotifizyWidget4x2()
}
