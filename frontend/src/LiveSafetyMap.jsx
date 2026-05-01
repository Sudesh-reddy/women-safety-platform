import L from "leaflet";
import { Circle, MapContainer, Marker, Popup, TileLayer } from "react-leaflet";
import marker2x from "leaflet/dist/images/marker-icon-2x.png";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";

delete L.Icon.Default.prototype._getIconUrl;

L.Icon.Default.mergeOptions({
  iconRetinaUrl: marker2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow
});

const defaultCenter = [13.0827, 80.2707];

function LiveSafetyMap({ mapFeed }) {
  const center = mapFeed?.userLocation
    ? [mapFeed.userLocation.latitude, mapFeed.userLocation.longitude]
    : mapFeed?.alertPins?.[0]
      ? [mapFeed.alertPins[0].latitude, mapFeed.alertPins[0].longitude]
      : defaultCenter;

  return (
    <div className="map-shell">
      <MapContainer
        key={center.join("-")}
        center={center}
        zoom={12}
        scrollWheelZoom
        className="leaflet-map"
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        {mapFeed?.userLocation && (
          <>
            <Marker position={[mapFeed.userLocation.latitude, mapFeed.userLocation.longitude]}>
              <Popup>
                <strong>{mapFeed.userLocation.label}</strong>
                <div>{mapFeed.userLocation.details}</div>
              </Popup>
            </Marker>
            <Circle
              center={[mapFeed.userLocation.latitude, mapFeed.userLocation.longitude]}
              radius={300}
              pathOptions={{ color: "#2b7fff", fillColor: "#2b7fff", fillOpacity: 0.12 }}
            />
          </>
        )}

        {mapFeed?.alertPins?.map((pin) => (
          <Circle
            key={`alert-${pin.id}`}
            center={[pin.latitude, pin.longitude]}
            radius={250}
            pathOptions={{ color: "#d6455d", fillColor: "#d6455d", fillOpacity: 0.18 }}
          >
            <Popup>
              <strong>{pin.label}</strong>
              <div>{pin.details}</div>
            </Popup>
          </Circle>
        ))}

        {mapFeed?.reportPins?.map((pin) => (
          <Circle
            key={`report-${pin.id}`}
            center={[pin.latitude, pin.longitude]}
            radius={180}
            pathOptions={{ color: "#c48321", fillColor: "#f3bc62", fillOpacity: 0.16 }}
          >
            <Popup>
              <strong>{pin.label}</strong>
              <div>{pin.details}</div>
            </Popup>
          </Circle>
        ))}

        {mapFeed?.resourcePins?.map((pin) => (
          <Marker key={`resource-${pin.id}`} position={[pin.latitude, pin.longitude]}>
            <Popup>
              <strong>{pin.label}</strong>
              <div>{pin.details}</div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}

export default LiveSafetyMap;
