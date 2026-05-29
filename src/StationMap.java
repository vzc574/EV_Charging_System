import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.List;

public class StationMap {

    public void showMap() {
        Stage stage = new Stage();

        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        engine.loadContent(buildHtml());

        DatabaseHelper db = new DatabaseHelper();
        List<String[]> stations = db.getMapStations();

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState != Worker.State.SUCCEEDED) return;

            for (String[] s : stations) {
                try {
                    String name    = s[0].replace("'", "\\'").replace("\n", " ");
                    double lat     = Double.parseDouble(s[1]);
                    double lng     = Double.parseDouble(s[2]);
                    boolean avail  = s[3].trim().equalsIgnoreCase("Available");
                    String charger = s[4].replace("'", "\\'");
                    String price   = s[5];

                    // skip stations with no real coordinates
                    if (lat == 0.0 && lng == 0.0) continue;

                    String popup = "Status: " + s[3] + "&#10;Charger: " + charger + "&#10;Price: " + price + " ETB/min";
                    engine.executeScript(
                        "addStation('" + name + "'," + lat + "," + lng + "," + avail + ",'" + popup + "')"
                    );
                } catch (Exception ignored) {}
            }

            if (stations.stream().allMatch(s -> {
                try { return Double.parseDouble(s[1]) == 0.0 && Double.parseDouble(s[2]) == 0.0; }
                catch (Exception e) { return true; }
            })) {
                new Alert(Alert.AlertType.INFORMATION,
                    "No stations with GPS coordinates found.\nAdd stations with Latitude/Longitude to see them on the map."
                ).show();
            }
        });

        engine.getLoadWorker().exceptionProperty().addListener((obs, old, ex) -> {
            if (ex != null) {
                new Alert(Alert.AlertType.WARNING,
                    "Map requires internet to load OpenStreetMap tiles.\nCheck your connection."
                ).show();
            }
        });

        BorderPane root = new BorderPane(webView);
        Scene scene = new Scene(root, 1100, 700);
        stage.setTitle("Debre Birhan EV Station Map — Live");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.setMaximized(true);
        stage.show();
    }

    private String buildHtml() {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>" +
            "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
            "<style>" +
            "  body,html{margin:0;padding:0;height:100%}" +
            "  #map{width:100%;height:100vh}" +
            "  .info-box{" +
            "    position:absolute;bottom:20px;left:20px;z-index:1000;" +
            "    background:rgba(15,23,42,0.88);color:white;" +
            "    padding:12px 16px;border-radius:8px;font:14px Arial;" +
            "    border-left:4px solid #38bdf8;" +
            "  }" +
            "</style></head><body>" +
            "<div id='map'></div>" +
            "<div class='info-box'>Click anywhere on the map to find your nearest EV station.</div>" +
            "<script>" +

            // Map centered on Debre Birhan, Ethiopia
            "var map = L.map('map').setView([9.6836, 39.5328], 14);" +

            // OpenStreetMap tile layer
            "L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png',{" +
            "  attribution:'© <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> © <a href=\"https://carto.com/\">CARTO</a>'," +
            "  subdomains:'abcd', maxZoom:20" +
            "}).addTo(map);" +

            "var stationMarkers=[], userMarker=null, nearestLine=null;" +

            // Called from Java to place each station
            "function addStation(name, lat, lng, available, details){" +
            "  var color = available ? '#22c55e' : '#ef4444';" +
            "  var circle = L.circleMarker([lat,lng],{" +
            "    radius:18, fillColor:color, color:'white', weight:2.5, fillOpacity:0.9" +
            "  }).addTo(map);" +
            "  var icon = L.divIcon({" +
            "    html:'<div style=\"font-size:18px;line-height:1;text-align:center;margin-top:9px\">⚡</div>'," +
            "    className:'', iconSize:[36,36], iconAnchor:[18,18]" +
            "  });" +
            "  L.marker([lat,lng],{icon:icon}).addTo(map);" +
            "  circle.bindPopup('<b style=\"font-size:14px\">'+name+'</b><br>'+details.replace(/&#10;/g,'<br>'));" +
            "  circle.lat=lat; circle.lng=lng; circle.stationName=name;" +
            "  stationMarkers.push(circle);" +
            "}" +

            // Click handler: drop user pin + draw line to nearest station
            "map.on('click',function(e){" +
            "  var lat=e.latlng.lat, lng=e.latlng.lng;" +
            "  if(userMarker)  map.removeLayer(userMarker);" +
            "  if(nearestLine) map.removeLayer(nearestLine);" +
            "  userMarker=L.circleMarker([lat,lng],{" +
            "    radius:11,fillColor:'#3b82f6',color:'white',weight:3,fillOpacity:1" +
            "  }).addTo(map);" +
            "  userMarker.bindPopup('📍 <b>Your Location</b>').openPopup();" +
            "  if(stationMarkers.length===0) return;" +
            "  var best=stationMarkers[0], bestD=dist(lat,lng,best.lat,best.lng);" +
            "  stationMarkers.forEach(function(s){" +
            "    var d=dist(lat,lng,s.lat,s.lng);" +
            "    if(d<bestD){bestD=d;best=s;}" +
            "  });" +
            "  nearestLine=L.polyline([[lat,lng],[best.lat,best.lng]],{" +
            "    color:'#facc15',weight:3,dashArray:'10,6'" +
            "  }).addTo(map);" +
            "  var km=(bestD*111).toFixed(2);" +
            "  best.bindPopup('<b>Nearest Station</b><br>'+best.stationName+'<br>Distance: ~'+km+' km').openPopup();" +
            "});" +

            "function dist(a,b,c,d){return Math.sqrt((a-c)*(a-c)+(b-d)*(b-d));}" +
            "</script></body></html>";
    }
}
