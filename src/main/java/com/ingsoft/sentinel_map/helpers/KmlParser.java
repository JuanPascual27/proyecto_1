package com.ingsoft.sentinel_map.helpers;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.bson.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class KmlParser {
	public record ParsedFeature(Document geometry, Map<String,Object> properties) {}

	public List<ParsedFeature> parse(String kml, String riskType, String sourceId) throws Exception {
	    var factory = DocumentBuilderFactory.newInstance();
	    factory.setNamespaceAware(true);
	    var builder = factory.newDocumentBuilder();
	    var doc = builder.parse(new ByteArrayInputStream(kml.getBytes(StandardCharsets.UTF_8)));
	    doc.getDocumentElement().normalize();
	    
	    List<ParsedFeature> features = new ArrayList<>();
	    NodeList placemarks = doc.getElementsByTagNameNS("*", "Placemark");
	
	    for (int i = 0; i < placemarks.getLength(); i++) {
	    	Element pm = (Element) placemarks.item(i);
		    Map<String,Object> props = new HashMap<>();
		    props.put("riskType", riskType);
		    props.put("sourceId", sourceId);
		    String name = getTextContentNS(pm, "*", "name");
		    if (name != null) props.put("name", name);
	    	Document geometry = null;
	    	Element point = getFirstChildElementNS(pm, "*", "Point");
	    	Element line  = getFirstChildElementNS(pm, "*", "LineString");
	    	Element poly  = getFirstChildElementNS(pm, "*", "Polygon");
	    	if (point != null)      geometry = parsePoint(point);
	    	else if (line != null)  geometry = parseLineString(line);
	    	else if (poly != null)  geometry = parsePolygon(poly);
	    	else continue;
	    	features.add(new ParsedFeature(geometry, props));
	    }
	    return features;
	}
	
	private Document parsePoint(Element pointEl) {
	    String coords = getTextContentNS(pointEl, "*", "coordinates");
	    double[] xy = parseLonLat(coords.trim());
	    return new Document("type", "Point")
	      .append("coordinates", Arrays.asList(xy[0], xy[1]));
    }
	
	private Document parseLineString(Element lineEl) {
	    String coords = getTextContentNS(lineEl, "*", "coordinates");
	    List<List<Double>> line = new ArrayList<>();
	    for (String token : coords.trim().split("\\s+")) {
	    	if (token.isBlank()) continue;
	    	double[] xy = parseLonLat(token);
	    	line.add(Arrays.asList(xy[0], xy[1]));
	    }
	    return new Document("type", "LineString").append("coordinates", line);
	}
	
	private Document parsePolygon(Element polyEl) {
	    Element outer = getFirstChildElementNS(polyEl, "*", "outerBoundaryIs");
	    Element outerRing = outer != null ? getFirstChildElementNS(outer, "*", "LinearRing") : null;
	    String outerCoords = outerRing != null ? getTextContentNS(outerRing, "*", "coordinates") : null;
	    if (outerCoords == null) return null;
	
	    List<List<List<Double>>> polygon = new ArrayList<>();
	    List<List<Double>> exterior = parseRing(outerCoords);
	    polygon.add(exterior);
	
	    NodeList inners = polyEl.getElementsByTagNameNS("*", "innerBoundaryIs");
	    for (int i = 0; i < inners.getLength(); i++) {
	    	Element inner = (Element) inners.item(i);
	    	Element ring = getFirstChildElementNS(inner, "*", "LinearRing");
	    	if (ring != null) {
	    		String c = getTextContentNS(ring, "*", "coordinates");
	    		polygon.add(parseRing(c));
	    	}
	    }
	
	    return new Document("type", "Polygon").append("coordinates", polygon);
    }
	
	private List<List<Double>> parseRing(String coords) {
	    List<List<Double>> ring = new ArrayList<>();
	    for (String token : coords.trim().split("\\s+")) {
	    	if (token.isBlank()) continue;
	    	double[] xy = parseLonLat(token);
	    	ring.add(Arrays.asList(xy[0], xy[1]));
	    }
	    if (!ring.isEmpty()) {
	    	var first = ring.get(0);
	    	var last  = ring.get(ring.size() - 1);
	    	if (!first.equals(last)) ring.add(List.of(first.get(0), first.get(1)));
	    }
	    return ring;
	}
	
	private double[] parseLonLat(String coord) {
	    String[] parts = coord.split(",");
	    double lon = Double.parseDouble(parts[0]);
	    double lat = Double.parseDouble(parts[1]);
	    return new double[]{lon, lat};
	}
	
	private static Element getFirstChildElementNS(Element parent, String ns, String localName) {
	    NodeList list = parent.getElementsByTagNameNS(ns, localName);
	    return list.getLength() > 0 ? (Element) list.item(0) : null;
    }
	
	private static String getTextContentNS(Element parent, String ns, String localName) {
	    Element el = getFirstChildElementNS(parent, ns, localName);
	    return el != null ? el.getTextContent() : null;
	}

}
