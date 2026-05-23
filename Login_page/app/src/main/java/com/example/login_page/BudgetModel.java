package com.example.login_page;

public class BudgetModel {
    public String title;
    public String amount;
    public String subTitle;
    public String tag;
    public String status;

    public BudgetModel(String title, String amount, String subTitle, String tag, String status) {
        this.title = title;
        this.amount = amount;
        this.subTitle = subTitle;
        this.tag = tag;
        this.status = status;
    }
}