package com.prajwal.webhook.dto;

public class SubmitRequest {
	private String finalQuery;

    public SubmitRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

}
