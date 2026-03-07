package com.app.response;

public class Response {

    private String status;
    private Object res;

    public Response() {
    }

    public Response(String status, Object res) {
        this.status = status;
        this.res = res;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Object getRes() {
        return res;
    }

    public void setRes(Object res) {
        this.res = res;
    }
}
