package com.yuanxian.common.utils.ip;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.http.YxHttpUtils;

/**
 * 获取地址类
 * 
 * @author yuanxian
 */
public class YxAddressUtils
{
    private static final Logger log = LoggerFactory.getLogger(YxAddressUtils.class);

    // IP地址查询
    public static final String IP_URL = "http://whois.pconline.com.cn/ipJson.jsp";

    // 未知地址
    public static final String UNKNOWN = "XX XX";

    public static String getRealAddressByIP(String ip)
    {
        // 内网不查询
        if (YxIpUtils.internalIp(ip))
        {
            return "内网IP";
        }
        if (YxYuanxianConfig.isAddressEnabled())
        {
            try
            {
                String rspStr = YxHttpUtils.sendGet(IP_URL, "ip=" + ip + "&json=true", YxConstants.GBK);
                if (YxStringUtils.isEmpty(rspStr))
                {
                    log.error("获取地理位置异常 {}", ip);
                    return UNKNOWN;
                }
                JSONObject obj = JSON.parseObject(rspStr);
                String region = obj.getString("pro");
                String city = obj.getString("city");
                return String.format("%s %s", region, city);
            }
            catch (Exception e)
            {
                log.error("获取地理位置异常 {}", ip);
            }
        }
        return UNKNOWN;
    }
}
