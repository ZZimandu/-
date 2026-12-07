"use client";

import { setWorkerUrl } from "maplibre-gl";
import { Map, Marker } from "react-map-gl/maplibre";
import type { Map as MapLibreMap } from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";

setWorkerUrl(
  new URL(
    "maplibre-gl/dist/maplibre-gl-worker.mjs",
    import.meta.url,
  ).toString(),
);

type Location = {
  id: string;
  lat: number;
  lng: number;
  label: string;
};

function applyKoreanLabels(map: MapLibreMap) {
  for (const layer of map.getStyle().layers ?? []) {
    if (layer.type === "symbol" && layer.layout?.["text-field"] !== undefined) {
      map.setLayoutProperty(layer.id, "text-field", [
        "coalesce",
        ["get", "name:ko"],
        ["get", "name"],
      ]);
    }
  }
}

export default function MapView({ locations }: { locations: Location[] }) {
  return (
    <Map
      initialViewState={{
        longitude: 126.978,
        latitude: 37.5665,
        zoom: 13,
      }}

      // mapStyle={process.env.NEXT_PUBLIC_MAP_STYLE_URL!}
      mapStyle="https://tiles.openfreemap.org/styles/positron"
      style={{ width: "100%", height: 500, borderRadius: "12px" }}
      onLoad={(event) => applyKoreanLabels(event.target as MapLibreMap)}
    >
      {locations.map((location) => (
        <MapMarker key={location.id} location={location} />
      ))}
    </Map>
  );
}

function MapMarker({ location }: { location: Location }) {
  return (
    <Marker longitude={location.lng} latitude={location.lat} anchor="bottom">
      <div className="cursor-pointer bg-red-500 p-2" title={location.label}>
        <span>ok</span>
      </div>
    </Marker>
  );
}
