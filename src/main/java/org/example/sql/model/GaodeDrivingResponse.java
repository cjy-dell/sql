package org.example.sql.model;

import lombok.Data;

import java.util.List;

@Data
public class GaodeDrivingResponse {
    private int status;
    private String info;
    private int infocode;
    private int count;
    private Route route;

    @Data
    public static class Route {
        private String origin;
        private String destination;
        private List<Path> paths;

        @Data
        public static class Path {
            private double distance;
            private boolean restriction;
            private List<Step> steps;

            @Data
            public static class Step {
                private String instruction;
                private String orientation;
                private String road_name;
                private double step_distance;
                private String show_fields;
                private Cost cost;

                @Data
                public static class Cost {
                    private int duration;
                    private double tolls;
                    private double toll_distance;
                    private String toll_road;
                    private double taxi_fee;
                    private int traffic_lights;
                    private List<Tmc> tmcs;

                    @Data
                    public static class Tmc {
                        private String tmc_status;
                        private double tmc_distance;
                        private String tmc_polyline;
                        private Navi navi;

                        @Data
                        public static class Navi {
                            private String action;
                            private String assistant_action;
                            private List<City> cities;

                            @Data
                            public static class City {
                                private int adcode;
                                private int citycode;
                                private String city;
                                private List<District> district;

                                @Data
                                public static class District {
                                    private String name;
                                    private int adcode;
                                    private String polyline;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
