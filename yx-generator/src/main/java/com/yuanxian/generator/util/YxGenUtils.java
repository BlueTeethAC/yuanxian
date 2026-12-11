package com.yuanxian.generator.util;

import java.util.Arrays;
import org.apache.commons.lang3.RegExUtils;
import com.yuanxian.common.constant.YxGenConstants;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.generator.config.YxGenConfig;
import com.yuanxian.generator.domain.YxGenTable;
import com.yuanxian.generator.domain.YxGenTableColumn;

/**
 * 代码生成器 工具类
 * 
 * @author yuanxian
 */
public class YxGenUtils
{
    /**
     * 初始化表信息
     */
    public static void initTable(YxGenTable genTable, String operName)
    {
        // 类名统一加 Yx 前缀（与底座命名一致）
        genTable.setClassName("Yx" + convertClassName(genTable.getTableName()));
        genTable.setPackageName(YxGenConfig.getPackageName());
        genTable.setModuleName(getModuleName(YxGenConfig.getPackageName()));
        genTable.setBusinessName(getBusinessName(genTable.getTableName()));
        genTable.setFunctionName(replaceText(genTable.getTableComment()));
        genTable.setFunctionAuthor(YxGenConfig.getAuthor());
        genTable.setCreateBy(operName);
    }

    /**
     * 初始化列属性字段
     */
    public static void initColumnField(YxGenTableColumn column, YxGenTable table)
    {
        String dataType = getDbType(column.getColumnType());
        String columnName = column.getColumnName();
        column.setTableId(table.getTableId());
        column.setCreateBy(table.getCreateBy());
        // 设置java字段名
        column.setJavaField(YxStringUtils.toCamelCase(columnName));
        // 设置默认类型
        column.setJavaType(YxGenConstants.TYPE_STRING);
        column.setQueryType(YxGenConstants.QUERY_EQ);

        if (arraysContains(YxGenConstants.COLUMNTYPE_STR, dataType) || arraysContains(YxGenConstants.COLUMNTYPE_TEXT, dataType))
        {
            // 字符串长度超过500设置为文本域
            Integer columnLength = getColumnLength(column.getColumnType());
            String htmlType = columnLength >= 500 || arraysContains(YxGenConstants.COLUMNTYPE_TEXT, dataType) ? YxGenConstants.HTML_TEXTAREA : YxGenConstants.HTML_INPUT;
            column.setHtmlType(htmlType);
        }
        else if (arraysContains(YxGenConstants.COLUMNTYPE_TIME, dataType))
        {
            column.setJavaType(YxGenConstants.TYPE_DATE);
            column.setHtmlType(YxGenConstants.HTML_DATETIME);
        }
        else if (arraysContains(YxGenConstants.COLUMNTYPE_NUMBER, dataType))
        {
            column.setHtmlType(YxGenConstants.HTML_INPUT);

            // 如果是浮点型 统一用BigDecimal
            String[] str = YxStringUtils.split(YxStringUtils.substringBetween(column.getColumnType(), "(", ")"), ",");
            if (str != null && str.length == 2 && Integer.parseInt(str[1]) > 0)
            {
                column.setJavaType(YxGenConstants.TYPE_BIGDECIMAL);
            }
            // 如果是整形
            else if (str != null && str.length == 1 && Integer.parseInt(str[0]) <= 10)
            {
                column.setJavaType(YxGenConstants.TYPE_INTEGER);
            }
            // 长整形
            else
            {
                column.setJavaType(YxGenConstants.TYPE_LONG);
            }
        }

        // 插入字段（默认所有字段都需要插入）
        column.setIsInsert(YxGenConstants.REQUIRE);

        // 编辑字段
        if (!arraysContains(YxGenConstants.COLUMNNAME_NOT_EDIT, columnName) && !column.isPk())
        {
            column.setIsEdit(YxGenConstants.REQUIRE);
        }
        // 列表字段
        if (!arraysContains(YxGenConstants.COLUMNNAME_NOT_LIST, columnName) && !column.isPk())
        {
            column.setIsList(YxGenConstants.REQUIRE);
        }
        // 查询字段
        if (!arraysContains(YxGenConstants.COLUMNNAME_NOT_QUERY, columnName) && !column.isPk())
        {
            column.setIsQuery(YxGenConstants.REQUIRE);
        }

        // 查询字段类型
        if (YxStringUtils.endsWithIgnoreCase(columnName, "name"))
        {
            column.setQueryType(YxGenConstants.QUERY_LIKE);
        }
        // 状态字段设置单选框
        if (YxStringUtils.endsWithIgnoreCase(columnName, "status"))
        {
            column.setHtmlType(YxGenConstants.HTML_RADIO);
        }
        // 类型&性别字段设置下拉框
        else if (YxStringUtils.endsWithIgnoreCase(columnName, "type")
                || YxStringUtils.endsWithIgnoreCase(columnName, "sex"))
        {
            column.setHtmlType(YxGenConstants.HTML_SELECT);
        }
        // 图片字段设置图片上传控件
        else if (YxStringUtils.endsWithIgnoreCase(columnName, "image"))
        {
            column.setHtmlType(YxGenConstants.HTML_IMAGE_UPLOAD);
        }
        // 文件字段设置文件上传控件
        else if (YxStringUtils.endsWithIgnoreCase(columnName, "file"))
        {
            column.setHtmlType(YxGenConstants.HTML_FILE_UPLOAD);
        }
        // 内容字段设置富文本控件
        else if (YxStringUtils.endsWithIgnoreCase(columnName, "content"))
        {
            column.setHtmlType(YxGenConstants.HTML_EDITOR);
        }
    }

    /**
     * 校验数组是否包含指定值
     * 
     * @param arr 数组
     * @param targetValue 值
     * @return 是否包含
     */
    public static boolean arraysContains(String[] arr, String targetValue)
    {
        return Arrays.asList(arr).contains(targetValue);
    }

    /**
     * 获取模块名
     * 
     * @param packageName 包名
     * @return 模块名
     */
    public static String getModuleName(String packageName)
    {
        int lastIndex = packageName.lastIndexOf(".");
        int nameLength = packageName.length();
        return YxStringUtils.substring(packageName, lastIndex + 1, nameLength);
    }

    /**
     * 获取业务名
     * 
     * @param tableName 表名
     * @return 业务名
     */
    public static String getBusinessName(String tableName)
    {
        int lastIndex = tableName.lastIndexOf("_");
        int nameLength = tableName.length();
        return YxStringUtils.substring(tableName, lastIndex + 1, nameLength);
    }

    /**
     * 表名转换成Java类名
     * 
     * @param tableName 表名称
     * @return 类名
     */
    public static String convertClassName(String tableName)
    {
        boolean autoRemovePre = YxGenConfig.getAutoRemovePre();
        String tablePrefix = YxGenConfig.getTablePrefix();
        if (autoRemovePre && YxStringUtils.isNotEmpty(tablePrefix))
        {
            String[] searchList = YxStringUtils.split(tablePrefix, ",");
            tableName = replaceFirst(tableName, searchList);
        }
        return YxStringUtils.convertToCamelCase(tableName);
    }

    /**
     * 批量替换前缀
     * 
     * @param replacementm 替换值
     * @param searchList 替换列表
     * @return
     */
    public static String replaceFirst(String replacementm, String[] searchList)
    {
        String text = replacementm;
        for (String searchString : searchList)
        {
            if (replacementm.startsWith(searchString))
            {
                text = replacementm.replaceFirst(searchString, "");
                break;
            }
        }
        return text;
    }

    /**
     * 关键字替换
     * 
     * @param text 需要被替换的名字
     * @return 替换后的名字
     */
    public static String replaceText(String text)
    {
        return RegExUtils.replaceAll(text, "(?:表|若依)", "");
    }

    /**
     * 获取数据库类型字段
     * 
     * @param columnType 列类型
     * @return 截取后的列类型
     */
    public static String getDbType(String columnType)
    {
        if (YxStringUtils.indexOf(columnType, "(") > 0)
        {
            return YxStringUtils.substringBefore(columnType, "(");
        }
        else
        {
            return columnType;
        }
    }

    /**
     * 获取字段长度
     * 
     * @param columnType 列类型
     * @return 截取后的列类型
     */
    public static Integer getColumnLength(String columnType)
    {
        if (YxStringUtils.indexOf(columnType, "(") > 0)
        {
            String length = YxStringUtils.substringBetween(columnType, "(", ")");
            return Integer.valueOf(length);
        }
        else
        {
            return 0;
        }
    }
}
