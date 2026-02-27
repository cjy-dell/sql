package org.example.sql.model;

import java.util.List;

/**
 * 高德地图API响应模型
 * 包含POI搜索、驾车路径规划和步行路径规划的响应数据结构
 */
public class GaodeResponse {
    private String status;
    private String info;
    private String infocode;
    private String count;
    private List<Poi> pois;
    private Route route;
    private WalkingRoute walkingRoute;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public String getInfocode() {
        return infocode;
    }

    public void setInfocode(String infocode) {
        this.infocode = infocode;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public List<Poi> getPois() {
        return pois;
    }

    public void setPois(List<Poi> pois) {
        this.pois = pois;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public WalkingRoute getWalkingRoute() {
        return walkingRoute;
    }

    public void setWalkingRoute(WalkingRoute walkingRoute) {
        this.walkingRoute = walkingRoute;
    }

    /**
     * POI点模型
     */
    public static class Poi {
        private String id;
        private String name;
        private String location;
        private String address;
        private String tel;
        private String poiType;
        private String type;
        private String distance;
        private String typecode;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getTel() {
            return tel;
        }

        public void setTel(String tel) {
            this.tel = tel;
        }

        public String getPoiType() {
            return poiType;
        }

        public void setPoiType(String poiType) {
            this.poiType = poiType;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getTypecode() {
            return typecode;
        }

        public void setTypecode(String typecode) {
            this.typecode = typecode;
        }
    }

    /**
     * 驾车路线模型
     */
    public static class Route {
        private String origin;
        private String destination;
        private String distance;
        private String duration;
        private String taxiCost;
        private List<Step> steps;
        private List<Waypoint> waypoints;

        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public String getDestination() {
            return destination;
        }

        public void setDestination(String destination) {
            this.destination = destination;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getDuration() {
            return duration;
        }

        public void setDuration(String duration) {
            this.duration = duration;
        }

        public String getTaxiCost() {
            return taxiCost;
        }

        public void setTaxiCost(String taxiCost) {
            this.taxiCost = taxiCost;
        }

        public List<Step> getSteps() {
            return steps;
        }

        public void setSteps(List<Step> steps) {
            this.steps = steps;
        }

        public List<Waypoint> getWaypoints() {
            return waypoints;
        }

        public void setWaypoints(List<Waypoint> waypoints) {
            this.waypoints = waypoints;
        }
    }

    /**
     * 驾车步骤模型
     */
    public static class Step {
        private String instruction;
        private String distance;
        private String duration;
        private String orientation;
        private String road;
        private String action;
        private String assistantAction;

        public String getInstruction() {
            return instruction;
        }

        public void setInstruction(String instruction) {
            this.instruction = instruction;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getDuration() {
            return duration;
        }

        public void setDuration(String duration) {
            this.duration = duration;
        }

        public String getOrientation() {
            return orientation;
        }

        public void setOrientation(String orientation) {
            this.orientation = orientation;
        }

        public String getRoad() {
            return road;
        }

        public void setRoad(String road) {
            this.road = road;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getAssistantAction() {
            return assistantAction;
        }

        public void setAssistantAction(String assistantAction) {
            this.assistantAction = assistantAction;
        }
    }

    /**
     * 驾车途经点模型
     */
    public static class Waypoint {
        private String waypoint;

        public String getWaypoint() {
            return waypoint;
        }

        public void setWaypoint(String waypoint) {
            this.waypoint = waypoint;
        }
    }

    /**
     * 步行路线模型
     */
    public static class WalkingRoute {
        private String origin;
        private String destination;
        private List<WalkingPath> paths;

        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public String getDestination() {
            return destination;
        }

        public void setDestination(String destination) {
            this.destination = destination;
        }

        public List<WalkingPath> getPaths() {
            return paths;
        }

        public void setPaths(List<WalkingPath> paths) {
            this.paths = paths;
        }
    }

    /**
     * 步行路径模型
     */
    public static class WalkingPath {
        private String distance;
        private String duration;
        private List<WalkingStep> steps;

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getDuration() {
            return duration;
        }

        public void setDuration(String duration) {
            this.duration = duration;
        }

        public List<WalkingStep> getSteps() {
            return steps;
        }

        public void setSteps(List<WalkingStep> steps) {
            this.steps = steps;
        }
    }

    /**
     * 步行步骤模型
     */
    public static class WalkingStep {
        private String instruction;
        private String distance;
        private String duration;
        private String orientation;
        private String action;
        private String assistantAction;

        public String getInstruction() {
            return instruction;
        }

        public void setInstruction(String instruction) {
            this.instruction = instruction;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getDuration() {
            return duration;
        }

        public void setDuration(String duration) {
            this.duration = duration;
        }

        public String getOrientation() {
            return orientation;
        }

        public void setOrientation(String orientation) {
            this.orientation = orientation;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getAssistantAction() {
            return assistantAction;
        }

        public void setAssistantAction(String assistantAction) {
            this.assistantAction = assistantAction;
        }
    }
}
