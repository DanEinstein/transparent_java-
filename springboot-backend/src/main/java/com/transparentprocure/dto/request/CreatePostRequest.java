package com.transparentprocure.dto.request;

import java.util.List;

public class CreatePostRequest {
    private String ward;
    private String title;
    private String content;
    private List<String> images;
    private String status = "on_schedule";
    private GeoTagRequest geoTag;

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public GeoTagRequest getGeoTag() {
        return geoTag;
    }

    public void setGeoTag(GeoTagRequest geoTag) {
        this.geoTag = geoTag;
    }

    public static class GeoTagRequest {
        private double lat;
        private double lng;
        private String location;

        public double getLat() {
            return lat;
        }

        public void setLat(double lat) {
            this.lat = lat;
        }

        public double getLng() {
            return lng;
        }

        public void setLng(double lng) {
            this.lng = lng;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }
    }
}
