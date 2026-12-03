import { AlertTriangle, Clock, ExternalLink, FileText, MapPin } from "lucide-react";
import { Button, Modal } from "../../components/SharedComponents";
import type { AdminLiveLocation, EmergencyReport } from "../../services/EmergencyResponseService";
import { openStreetMapUrl } from "../shared/OrganizationLiveMapModel";

export function AdminEmergencyAlertModal({
  alert,
  livePoint,
  activeCount,
  onDismiss,
  onTrack,
  onOpenResponse,
}: {
  alert: EmergencyReport;
  livePoint: AdminLiveLocation | null;
  activeCount: number;
  onDismiss: () => void;
  onTrack: () => void;
  onOpenResponse: () => void;
}) {
  return (
    <Modal title="Emergency response alert" onClose={onDismiss}>
      <div className="emergency-alert-modal" data-testid="admin-emergency-alert-modal">
        <div className="emergency-alert-modal-banner">
          <div className="emergency-alert-modal-meta">
            <span className="tag emergency-alert-modal-badge">
              <AlertTriangle size={14} aria-hidden="true" /> Emergency
            </span>
            {activeCount > 1 && <span>1 of {activeCount} active</span>}
          </div>
          <h3>{alert.ownerName}</h3>
          {alert.createdAt > 0 && (
            <small>
              <Clock size={13} aria-hidden="true" /> {new Date(alert.createdAt).toLocaleString()}
            </small>
          )}
        </div>

        <div className="emergency-location-box">
          {livePoint ? (
            <>
              <p className="emergency-alert-modal-meta">
                <span
                  className={`org-map-dot ${livePoint.active ? "live" : "last-known"}`}
                  aria-hidden="true"
                />
                <strong>{livePoint.active ? "Live sharing active" : "Last known location"}</strong>
                <span>· Updated {new Date(livePoint.updatedAt).toLocaleString()}</span>
              </p>
              <p>
                Coordinates: {livePoint.latitude.toFixed(5)}, {livePoint.longitude.toFixed(5)}
                {livePoint.accuracy !== null ? ` (±${Math.round(livePoint.accuracy)} m)` : ""}
              </p>
              <a
                className="text-link"
                href={openStreetMapUrl(livePoint.latitude, livePoint.longitude)}
                target="_blank"
                rel="noopener noreferrer"
              >
                Open in OpenStreetMap <ExternalLink size={14} aria-hidden="true" />
              </a>
            </>
          ) : (
            <p>No live location shared yet for this account.</p>
          )}
        </div>

        <p className="help-note">This workspace does not dispatch emergency services.</p>

        <div className="emergency-alert-modal-actions">
          <Button onClick={onTrack}>
            <MapPin size={16} aria-hidden="true" /> Track live location
          </Button>
          <Button variant="outline" onClick={onOpenResponse}>
            <FileText size={16} aria-hidden="true" /> Review emergency response
          </Button>
          <Button variant="quiet" onClick={onDismiss}>
            Dismiss
          </Button>
        </div>
      </div>
    </Modal>
  );
}
