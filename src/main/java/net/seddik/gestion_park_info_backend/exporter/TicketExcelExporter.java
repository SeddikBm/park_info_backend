package net.seddik.gestion_park_info_backend.exporter;

import net.seddik.gestion_park_info_backend.dtos.TicketStatsDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xddf.usermodel.chart.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class TicketExcelExporter {

    public ByteArrayInputStream exportStats(TicketStatsDTO stats) throws IOException {

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Statistiques des Tickets");

        int chartIndex = 0;

        chartIndex = createPieChart(sheet, chartIndex, stats.getTicketsByStatus());
        chartIndex = createBarChart(sheet, chartIndex, stats.getTicketsByDivision());
        chartIndex = createLineChart(sheet, chartIndex, stats.getMonthlyAvgResolutionTimeDays());
        createGroupedBarChart(sheet, chartIndex, stats.getMonthlyCreations(), stats.getMonthlyClosures());


        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return new ByteArrayInputStream(out.toByteArray());
    }


    private int createPieChart(XSSFSheet sheet, int chartIndex, Map<String, Long> data) {
        int rowOffset = chartIndex * 30;
        int i = 0;
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            Row row = sheet.createRow(rowOffset + i);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
            i++;
        }

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 3, rowOffset, 12, rowOffset + 15);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Répartition des Tickets par Statut");
        chart.setTitleOverlay(false);

        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.RIGHT);

        String[] categories = data.keySet().toArray(new String[0]);
        Long[] values = data.values().toArray(new Long[0]);

        XDDFDataSource<String> cat = XDDFDataSourcesFactory.fromArray(categories);
        XDDFNumericalDataSource<Long> val = XDDFDataSourcesFactory.fromArray(values);

        XDDFPieChartData pie = (XDDFPieChartData) chart.createData(ChartTypes.PIE, null, null);
        pie.setVaryColors(true);
        pie.addSeries(cat, val);
        chart.plot(pie);

        return chartIndex + 1;
    }
    private int createBarChart(XSSFSheet sheet, int chartIndex, Map<String, Long> data) {
        int rowOffset = chartIndex * 30;
        int i = 0;
        if(data == null){
            return 0;
        }

        for (Map.Entry<String, Long> entry : data.entrySet()) {
            Row row = sheet.createRow(rowOffset + i);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
            i++;
        }

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 3, rowOffset, 13, rowOffset + 15);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Nombre de Tickets par Division");
        chart.setTitleOverlay(false);

        XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle("Divisions");

        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle("valeurs");

        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.RIGHT);

        String[] categories = data.keySet().toArray(new String[0]);
        Long[] values = data.values().toArray(new Long[0]);

        XDDFCategoryDataSource cat = XDDFDataSourcesFactory.fromArray(categories);
        XDDFNumericalDataSource<Long> val = XDDFDataSourcesFactory.fromArray(values);

        XDDFBarChartData bar = (XDDFBarChartData) chart.createData(ChartTypes.BAR, bottomAxis, leftAxis);
        bar.setBarDirection(BarDirection.COL);
        bar.addSeries(cat, val).setTitle("division",null);
        chart.plot(bar);

        return chartIndex + 1;
    }
    private int createLineChart(XSSFSheet sheet, int chartIndex, Map<String, Double> data) {
        int rowOffset = chartIndex * 30;
        int i = 0;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            Row row = sheet.createRow(rowOffset + i);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
            i++;
        }

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 3, rowOffset, 12, rowOffset + 15);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Temps Moyen de Résolution des Tickets (par Mois)");
        chart.setTitleOverlay(false);

        XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle("Jours");
        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle("Valeurs");
        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.RIGHT);

        String[] categories = data.keySet().toArray(new String[0]);
        Double[] values = data.values().toArray(new Double[0]);

        XDDFCategoryDataSource cat = XDDFDataSourcesFactory.fromArray(categories);
        XDDFNumericalDataSource<Double> val = XDDFDataSourcesFactory.fromArray(values);

        XDDFLineChartData lineChart = (XDDFLineChartData) chart.createData(ChartTypes.LINE, bottomAxis, leftAxis);
        lineChart.addSeries(cat, val);
        chart.plot(lineChart);

        return chartIndex + 1;
    }

    private void createGroupedBarChart(XSSFSheet sheet, int chartIndex, Map<String, Long> created, Map<String, Long> closed) {
        int rowOffset = chartIndex * 30;
        Set<String> months = new TreeSet<>(created.keySet());
        months.addAll(closed.keySet());

        int i = 0;
        for (String month : months) {
            Row row = sheet.createRow(rowOffset + i);
            row.createCell(0).setCellValue(month);
            row.createCell(1).setCellValue(created.getOrDefault(month, 0L));
            row.createCell(2).setCellValue(closed.getOrDefault(month, 0L));
            i++;
        }

        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 3, rowOffset, 13, rowOffset + 15);
        XSSFChart chart = drawing.createChart(anchor);
        chart.setTitleText("Évolution Mensuelle des Tickets (Créés vs Clôturés)");
        chart.setTitleOverlay(false);

        XDDFCategoryAxis bottomAxis = chart.createCategoryAxis(AxisPosition.BOTTOM);
        bottomAxis.setTitle("Catégorie");
        XDDFValueAxis leftAxis = chart.createValueAxis(AxisPosition.LEFT);
        leftAxis.setTitle("Nombre");
        XDDFChartLegend legend = chart.getOrAddLegend();
        legend.setPosition(LegendPosition.TOP);

        String[] catArray = months.toArray(new String[0]);
        Long[] creationArray = created.values().toArray(new Long[0]);
        Long[] closureArray = closed.values().toArray(new Long[0]);

        XDDFCategoryDataSource cat = XDDFDataSourcesFactory.fromArray(catArray);
        XDDFNumericalDataSource<Long> val1 = XDDFDataSourcesFactory.fromArray(creationArray);
        XDDFNumericalDataSource<Long> val2 = XDDFDataSourcesFactory.fromArray(closureArray);

        XDDFBarChartData data = (XDDFBarChartData) chart.createData(ChartTypes.BAR, bottomAxis, leftAxis);
        data.setBarGrouping(BarGrouping.CLUSTERED);
        data.setBarDirection(BarDirection.COL);
        data.addSeries(cat, val1).setTitle("Créés", null);
        data.addSeries(cat, val2).setTitle("Clôturés", null);
        chart.plot(data);

    }
}
