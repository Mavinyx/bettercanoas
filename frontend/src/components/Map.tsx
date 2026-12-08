import "leaflet/dist/leaflet.css";
import { useEffect, useMemo } from "react";
import L from "leaflet";
import { MapContainer, Marker, Popup, TileLayer, useMap } from "react-leaflet";
import type { PontoColeta } from "../types";
import "../css/components/map.css";

const CANOAS_CENTER: [number, number] = [-29.917, -51.183];

interface MapProps {
  pontosColeta: PontoColeta[];
  onSelectPonto?: (ponto: PontoColeta) => void;
}

function createPontoIcon(isEcoponto: boolean) {
  const bgColor = isEcoponto ? "#5e642c" : "#3c5759";
  const iconClass = isEcoponto ? "fa-recycle" : "fa-location-dot";

  return L.divIcon({
    className: "ponto-coleta-marker",
    html: `<div style="display:flex;align-items:center;justify-content:center;width:34px;height:34px;border-radius:9999px;background:${bgColor};color:#faf8f3;border:2px solid #faf8f3;box-shadow:0 4px 10px rgba(36,29,24,0.32);font-size:14px;"><i class="fa-solid ${iconClass}" aria-hidden="true"></i></div>`,
    iconSize: [34, 34],
    iconAnchor: [17, 34],
    popupAnchor: [0, -32],
  });
}

function MapViewportUpdater({ pontosColeta }: { pontosColeta: PontoColeta[] }) {
  const map = useMap();

  useEffect(() => {
    if (pontosColeta.length === 0) {
      map.setView(CANOAS_CENTER, 12, { animate: true });
      return;
    }

    if (pontosColeta.length === 1) {
      map.setView(
        [pontosColeta[0].latitude, pontosColeta[0].longitude],
        15,
        { animate: true }
      );
      return;
    }

    const bounds = L.latLngBounds(
      pontosColeta.map((ponto) => [ponto.latitude, ponto.longitude])
    );
    map.fitBounds(bounds, { padding: [40, 40], maxZoom: 15, animate: true });
  }, [map, pontosColeta]);

  return null;
}

function Map({ pontosColeta, onSelectPonto }: MapProps) {
  const ecopontoIcon = useMemo(() => createPontoIcon(true), []);
  const parceiroIcon = useMemo(() => createPontoIcon(false), []);

  const centro: [number, number] =
    pontosColeta.length > 0
      ? [pontosColeta[0].latitude, pontosColeta[0].longitude]
      : CANOAS_CENTER;

  return (
    <MapContainer
      center={centro}
      zoom={12}
      scrollWheelZoom={true}
      className="mapa"
    >
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      <MapViewportUpdater pontosColeta={pontosColeta} />

      {pontosColeta.map((ponto) => {
        const isEcoponto = ponto.nome.toLowerCase().includes("ecoponto");
        return (
          <Marker
            key={ponto.id}
            position={[ponto.latitude, ponto.longitude]}
            icon={isEcoponto ? ecopontoIcon : parceiroIcon}
          >
            <Popup>
              <div className="space-y-1.5 min-w-[180px] text-[#241d18]">
                <h3 className="text-sm font-bold leading-snug">{ponto.nome}</h3>
                <p className="text-xs text-[#6b6257] m-0">{ponto.endereco}</p>
                <p className="text-[11px] text-[#6b6257] m-0">
                  {ponto.horarioFuncionamento}
                </p>
                {onSelectPonto && (
                  <button
                    type="button"
                    onClick={() => onSelectPonto(ponto)}
                    className="mt-1 inline-flex items-center gap-1.5 rounded-full bg-[#5e642c] px-3 py-1 text-xs font-semibold text-[#faf8f3] hover:bg-[#4c5123] cursor-pointer"
                  >
                    <span>Ver detalhes</span>
                    <i className="fa-solid fa-arrow-right text-[10px]" aria-hidden="true" />
                  </button>
                )}
              </div>
            </Popup>
          </Marker>
        );
      })}
    </MapContainer>
  );
}

export default Map;
