import "leaflet/dist/leaflet.css";
import { useEffect } from "react";
import {
  CircleMarker,
  MapContainer,
  Popup,
  TileLayer,
  useMap,
} from "react-leaflet";
import { CANOAS_CENTER } from "../services/geocodingService";
import { CATEGORIA_LABELS, type StatusDenuncia } from "../types/denuncia";
import {
  STATUS_DENUNCIA_LABELS,
  type InspectorMapItem,
} from "../types/inspector";

interface InspectorMapProps {
  items: InspectorMapItem[];
  selectedId: number | null;
  focusPosition: { latitude: number; longitude: number; key: number } | null;
  onSelectReport: (id: number) => void;
}

function MapFlyController({
  focusPosition,
}: {
  focusPosition: { latitude: number; longitude: number; key: number } | null;
}) {
  const map = useMap();

  useEffect(() => {
    if (focusPosition && focusPosition.key > 0) {
      map.flyTo(
        [focusPosition.latitude, focusPosition.longitude],
        Math.max(map.getZoom(), 15),
        { duration: 0.7 }
      );
    }
  }, [focusPosition, map]);

  return null;
}

function getMarkerColors(status: StatusDenuncia, selected: boolean) {
  if (status === "CLEANED") {
    return {
      color: selected ? "#064e3b" : "#15803d",
      fillColor: "#22c55e",
    };
  }
  if (status === "REJECTED_AI") {
    return {
      color: selected ? "#1e293b" : "#475569",
      fillColor: "#94a3b8",
    };
  }
  return {
    color: selected ? "#7f1d1d" : "#b91c1c",
    fillColor: "#ef4444",
  };
}

export default function InspectorMap({
  items,
  selectedId,
  focusPosition,
  onSelectReport,
}: InspectorMapProps) {
  return (
    <div className="relative h-[460px] lg:h-[580px] w-full overflow-hidden rounded-xl border border-gray-200 shadow-sm">
      <MapContainer
        center={CANOAS_CENTER}
        zoom={12}
        className="h-full w-full z-0"
        scrollWheelZoom
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        <MapFlyController focusPosition={focusPosition} />

        {items.map((item) => {
          const isSelected = selectedId === item.id;
          const colors = getMarkerColors(item.status, isSelected);
          return (
            <CircleMarker
              key={item.id}
              center={[item.latitude, item.longitude]}
              radius={isSelected ? 11 : 8}
              pathOptions={{
                color: colors.color,
                fillColor: colors.fillColor,
                fillOpacity: 0.88,
                weight: isSelected ? 3 : 2,
              }}
              eventHandlers={{
                click: () => onSelectReport(item.id),
              }}
            >
              <Popup>
                <div className="space-y-1 text-xs min-w-[170px]">
                  <div className="font-bold text-gray-800">
                    Denúncia #{item.id}
                  </div>
                  <div>
                    <strong>Status:</strong>{" "}
                    {STATUS_DENUNCIA_LABELS[item.status] ?? item.status}
                  </div>
                  <div>
                    <strong>Categoria:</strong>{" "}
                    {CATEGORIA_LABELS[item.categoria] ?? item.categoria}
                  </div>
                  <div>
                    <strong>Severidade:</strong> {item.severidade}/5
                  </div>
                  {item.bairro && (
                    <div>
                      <strong>Bairro:</strong> {item.bairro}
                    </div>
                  )}
                  <button
                    type="button"
                    onClick={() => onSelectReport(item.id)}
                    className="btn btn-xs btn-primary text-white w-full mt-1"
                  >
                    Inspecionar
                  </button>
                </div>
              </Popup>
            </CircleMarker>
          );
        })}
      </MapContainer>

      <div className="absolute bottom-3 left-3 z-[400] rounded-lg bg-white/95 px-3 py-2 text-xs shadow border border-gray-200 flex flex-wrap gap-3">
        <span className="inline-flex items-center gap-1.5">
          <span className="inline-block h-3 w-3 rounded-full bg-red-500 border border-red-800" />
          Validada
        </span>
        <span className="inline-flex items-center gap-1.5">
          <span className="inline-block h-3 w-3 rounded-full bg-green-500 border border-green-800" />
          Limpo
        </span>
      </div>
    </div>
  );
}
