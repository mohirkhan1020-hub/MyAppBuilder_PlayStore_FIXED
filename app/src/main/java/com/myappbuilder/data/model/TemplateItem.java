package com.myappbuilder.data.model;

public class TemplateItem {
    public String title;
    public String category;
    public String imageUrl;
    public String sampleHtml;
    public String sampleCss;

    public TemplateItem(String title, String category, String imageUrl, String sampleHtml, String sampleCss) {
        this.title = title;
        this.category = category;
        this.imageUrl = imageUrl;
        this.sampleHtml = sampleHtml;
        this.sampleCss = sampleCss;
    }
}
