import { MapContainer, Marker, Popup, TileLayer } from 'react-leaflet';
import { useTranslation } from 'react-i18next';
import { marketMarkerIcon } from './leafletIcon';
import 'leaflet/dist/leaflet.css';

type MarketLocationMapProps = {
  lat: number;
  lng: number;
  label: string;
};

function externalMapsUrls(lat: number, lng: number) {
  return {
    google: `https://www.google.com/maps?q=${lat},${lng}`,
    osm: `https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=15/${lat}/${lng}`,
  };
}

export function MarketLocationMap({ lat, lng, label }: MarketLocationMapProps) {
  const { t } = useTranslation();
  const links = externalMapsUrls(lat, lng);

  return (
    <div className="space-y-2">
      <MapContainer
        center={[lat, lng]}
        zoom={15}
        scrollWheelZoom={false}
        className="h-56 w-full rounded-lg z-0"
        aria-label={label}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <Marker position={[lat, lng]} icon={marketMarkerIcon}>
          <Popup>
            <p className="mb-2 font-medium text-slate-900">{label}</p>
            <div className="flex flex-col gap-1 text-sm">
              <a
                href={links.google}
                target="_blank"
                rel="noopener noreferrer"
                className="text-secondary underline"
              >
                {t('markets.open_in_google_maps')}
              </a>
              <a
                href={links.osm}
                target="_blank"
                rel="noopener noreferrer"
                className="text-secondary underline"
              >
                {t('markets.open_in_osm')}
              </a>
            </div>
          </Popup>
        </Marker>
      </MapContainer>
      <p className="text-xs text-slate-500">{t('markets.map_external_hint')}</p>
    </div>
  );
}
