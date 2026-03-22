package com.transparentprocure.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaginatedResponse<T> {

    private boolean success;
    private int statusCode;
    private String message;
    private PaginatedData<T> data;
    private String timestamp;

    public PaginatedResponse(List<T> items, long total, int page, int limit, String itemsKey, String message) {
        this.success = true;
        this.statusCode = 200;
        this.message = message;
        this.data = new PaginatedData<>(items, total, page, limit, itemsKey);
        this.timestamp = Instant.now().toString();
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getMessage() {
        return message;
    }

    public PaginatedData<T> getData() {
        return data;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public static class PaginatedData<T> {
        private List<T> items;
        private long total;
        private int page;
        private int limit;
        private int totalPages;
        private String itemsKey;

        public PaginatedData(List<T> items, long total, int page, int limit, String itemsKey) {
            this.items = items;
            this.total = total;
            this.page = page;
            this.limit = limit;
            this.totalPages = (int) Math.ceil((double) total / limit);
            this.itemsKey = itemsKey;
        }

        public List<T> getItems() {
            return items;
        }

        public long getTotal() {
            return total;
        }

        public int getPage() {
            return page;
        }

        public int getLimit() {
            return limit;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public String getItemsKey() {
            return itemsKey;
        }
    }
}
