package com.cwg.billsnpay.dto.service;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 6/6/17 2:17 PM
 */

@Data
@Builder
public class ServiceUiItem implements Serializable {

    public static String UI_WIDGET_TYPE_SERVICE =  "widget.service";
    public static String UI_WIDGET_TYPE_PARTITION =  "widget.partition";

    private String name;

    private String id;

    private String description;

    private String icon;

    private String widgetType;

    private boolean displayWidget;



}
