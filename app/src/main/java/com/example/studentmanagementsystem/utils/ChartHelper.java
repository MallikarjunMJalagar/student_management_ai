package com.example.studentmanagementsystem.utils;

import android.graphics.Color;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.DefaultValueFormatter;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.Map;

/** Draws the simple charts (MPAndroidChart) used on the Dashboard and Reports screens. */
public class ChartHelper {
    private ChartHelper() { }
    private static final int[] COLORS = {Color.parseColor("#2F80FF"), Color.parseColor("#0A1931"), Color.parseColor("#2ECC71"),
            Color.parseColor("#F39C12"), Color.parseColor("#9B59B6"), Color.parseColor("#E74C3C")};

    public static void showPie(PieChart chart, Map<String, Integer> data) {
        if (data.isEmpty()) { chart.clear(); chart.setNoDataText("No students yet"); return; }
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> e : data.entrySet()) entries.add(new PieEntry(e.getValue(), e.getKey()));
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(COLORS);
        set.setValueTextColor(Color.WHITE);
        set.setValueTextSize(12f);
        PieData pie = new PieData(set);
        pie.setValueFormatter(new DefaultValueFormatter(0));
        chart.setData(pie);
        chart.getDescription().setEnabled(false);
        chart.setHoleRadius(45f);
        chart.setEntryLabelColor(Color.WHITE);
        chart.animateY(600);
        chart.invalidate();
    }

    public static void showBar(BarChart chart, Map<String, Integer> data) {
        if (data.isEmpty()) { chart.clear(); chart.setNoDataText("No students yet"); return; }
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            entries.add(new BarEntry(i++, e.getValue()));
            labels.add(e.getKey());
        }
        BarDataSet set = new BarDataSet(entries, "Students");
        set.setColor(Color.parseColor("#2F80FF"));
        BarData bar = new BarData(set);
        bar.setBarWidth(0.6f);
        bar.setValueFormatter(new DefaultValueFormatter(0));
        chart.setData(bar);
        XAxis x = chart.getXAxis();
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setDrawGridLines(false);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setGranularity(1f);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.animateY(600);
        chart.invalidate();
    }
}
