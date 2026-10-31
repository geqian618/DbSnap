package com.geqian.dbsnap.entity;

import com.geqian.dbsnap.common.bo.FieldDefinition;
import com.geqian.dbsnap.db.DefaultColumnHolder;
import com.geqian.document4j.common.annotation.TableField;
import com.geqian.document4j.html.HTMLTableInterceptor;
import com.geqian.document4j.markdown.MarkdownTableInterceptor;
import com.geqian.document4j.pdf.PDFTableInterceptor;
import com.geqian.document4j.word.WordTableInterceptor;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import lombok.Data;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableWidthType;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblGrid;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblLayoutType;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblLayoutType;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 列字段信息
 *
 * @author geqian
 * @date 10:45 2023/1/5
 */
@Data
public abstract class TableStructure implements WordTableInterceptor, PDFTableInterceptor, MarkdownTableInterceptor, HTMLTableInterceptor {

    @TableField(value = "序号", order = 1)
    private Integer number;


    @TableField(value = "列名", order = 2)
    private String columnName;


    @TableField(value = "数据类型", order = 3)
    private String columnType;


    @TableField(value = "允许空值", order = 4, exclude = true, enums = {"Y->YES", "N->NO"})
    private String isNullable;


    @TableField(value = "默认值", order = 5, enums = "null->NULL", exclude = true)
    private String columnDefault;


    @TableField(value = "备注", order = 6, enums = "null-> ")
    private String columnComment;

    @Override
    public List<String> interceptTableHeaders(List<String> headers, Class<?> type) {
        return getHeaders();
    }

    @Override
    public List<Field> interceptFields(Class<?> type, List<Field> fields) {
        return getFields(type);
    }

    private static final String BORDER_COLOR = "D0D5DD";
    private static final String HEADER_FILL = "F2F4F7";
    private static final BaseColor PDF_BORDER_COLOR = new BaseColor(0xD0, 0xD5, 0xDD);
    private static final BaseColor PDF_HEADER_BG = new BaseColor(0xF2, 0xF4, 0xF7);

    @Override
    public void interceptWordTable(XWPFTable table) {
        table.setCellMargins(60, 100, 60, 100);
        table.setTopBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);
        table.setBottomBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);
        table.setLeftBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);
        table.setRightBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);
        table.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);
        table.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, BORDER_COLOR);

        XWPFTableRow headerRow = table.getRow(0);
        if (headerRow == null) {
            return;
        }
        int columnCount = headerRow.getTableCells().size();
        if (columnCount == 0) {
            return;
        }
        int[] widths = columnWidths(columnCount, table.getWidth() > 0 ? table.getWidth() : 8306);

        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTTblLayoutType layout = tblPr.isSetTblLayout() ? tblPr.getTblLayout() : tblPr.addNewTblLayout();
        layout.setType(STTblLayoutType.FIXED);
        CTTblGrid grid = table.getCTTbl().getTblGrid();
        if (grid == null) {
            grid = table.getCTTbl().addNewTblGrid();
        }
        while (grid.sizeOfGridColArray() < columnCount) {
            grid.addNewGridCol();
        }
        for (int i = 0; i < columnCount; i++) {
            grid.getGridColArray(i).setW(BigInteger.valueOf(widths[i]));
        }

        for (XWPFTableRow row : table.getRows()) {
            row.setCantSplitRow(true);
            List<XWPFTableCell> cells = row.getTableCells();
            for (int i = 0; i < columnCount && i < cells.size(); i++) {
                cells.get(i).setWidthType(TableWidthType.DXA);
                cells.get(i).setWidth(String.valueOf(widths[i]));
            }
        }
        headerRow.setRepeatHeader(true);
    }

    @Override
    public void interceptWordHeaderCell(XWPFTableCell cell, XWPFParagraph paragraph, Class<?> type) {
        cell.setColor(HEADER_FILL);
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        for (XWPFRun run : paragraph.getRuns()) {
            run.setBold(true);
        }
    }

    @Override
    public void interceptWordContentCell(XWPFTableCell cell, org.apache.poi.wp.usermodel.Paragraph paragraph, Object value, Field field) {
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
        ParagraphAlignment alignment = centerColumn(field) ? ParagraphAlignment.CENTER : ParagraphAlignment.LEFT;
        for (XWPFParagraph cellParagraph : cell.getParagraphs()) {
            cellParagraph.setAlignment(alignment);
        }
    }

    @Override
    public void interceptPdfTable(PdfPTable table) {
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.setSplitRows(false);
        table.setSpacingAfter(4F);
        try {
            table.setWidths(columnWeights(table.getNumberOfColumns()));
        } catch (DocumentException e) {
            // 列宽只能在添加单元格前设置，此回调在表格创建时触发
        }
    }

    @Override
    public void interceptPdfHeaderCell(PdfPCell cell, Class<?> type) {
        cell.setBackgroundColor(PDF_HEADER_BG);
        applyPdfCellStyle(cell);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        Phrase phrase = cell.getPhrase();
        if (phrase != null && phrase.getFont() != null) {
            phrase.getFont().setStyle(Font.BOLD);
        }
    }

    @Override
    public void interceptPdfContentCell(PdfPCell cell, Object value, Field field) {
        applyPdfCellStyle(cell);
        cell.setHorizontalAlignment(centerColumn(field) ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
    }

    private static void applyPdfCellStyle(PdfPCell cell) {
        cell.setBorderColor(PDF_BORDER_COLOR);
        cell.setBorderWidth(0.5F);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPaddingTop(4F);
        cell.setPaddingBottom(4F);
        cell.setPaddingLeft(5F);
        cell.setPaddingRight(5F);
    }

    private static boolean centerColumn(Field field) {
        return field != null && ("number".equals(field.getName()) || "isNullable".equals(field.getName()));
    }

    private static int[] columnWidths(int columnCount, int totalWidth) {
        float[] weights = columnWeights(columnCount);
        int[] widths = new int[columnCount];
        int used = 0;
        for (int i = 0; i < columnCount; i++) {
            widths[i] = i == columnCount - 1 ? totalWidth - used : Math.round(totalWidth * weights[i] / 100F);
            used += widths[i];
        }
        return widths;
    }

    private static float[] columnWeights(int columnCount) {
        List<FieldDefinition> columns = DefaultColumnHolder.getDefaultColumns();
        float[] weights = new float[columnCount];
        float sum = 0;
        for (int i = 0; i < columnCount; i++) {
            String label = columns != null && i < columns.size() ? columns.get(i).getLabel() : null;
            weights[i] = defaultColumnWeight(label);
            sum += weights[i];
        }
        for (int i = 0; i < columnCount; i++) {
            weights[i] = weights[i] / sum * 100;
        }
        return weights;
    }

    private static float defaultColumnWeight(String label) {
        if (label == null) {
            return 20;
        }
        switch (label) {
            case "序号":
                return 9;
            case "列名":
                return 24;
            case "数据类型":
                return 20;
            case "允许空值":
                return 15;
            case "默认值":
                return 15;
            case "备注":
                return 30;
            default:
                return 20;
        }
    }

    private List<Field> getFields(Class<?> objectType) {
        List<Class<?>> classes = new ArrayList<>();
        Class<?> classType = objectType;
        while (!Objects.equals(classType, Object.class)) {
            classes.add(classType);
            classType = classType.getSuperclass();
        }

        Map<String, Field> fieldMap = classes.stream()
                .map(pojoClass -> Stream.of(pojoClass.getDeclaredFields()).collect(Collectors.toList()))
                .flatMap(Collection::stream)
                .filter(field -> field.isAnnotationPresent(TableField.class))
                .collect(Collectors.toMap(Field::getName, Function.identity(), (oldVal, newVal) -> oldVal));

        List<FieldDefinition> fieldDefinitions = DefaultColumnHolder.getDefaultColumns();

        return fieldDefinitions.stream()
                .map(fieldDefinition -> fieldMap.get(fieldDefinition.getValue()))
                .collect(Collectors.toList());

    }



    private List<String> getHeaders() {
        return DefaultColumnHolder.getDefaultColumns()
                .stream()
                .map(FieldDefinition::getLabel)
                .collect(Collectors.toList());
    }

}
