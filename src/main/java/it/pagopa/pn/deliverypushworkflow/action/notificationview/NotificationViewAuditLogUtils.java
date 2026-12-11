package it.pagopa.pn.deliverypushworkflow.action.notificationview;

import it.pagopa.pn.api.dto.events.NotificationViewActorInfo;
import it.pagopa.pn.commons.log.PnAuditLogBuilder;
import it.pagopa.pn.commons.utils.MDCUtils;
import it.pagopa.pn.deliverypushworkflow.dto.ext.delivery.notificationviewed.NotificationViewedInt;
import it.pagopa.pn.deliverypushworkflow.dto.mandate.DelegateInfoInt;

final class NotificationViewAuditLogUtils {
    private NotificationViewAuditLogUtils() {
    }

    static PnAuditLogBuilder enrichWithActor(PnAuditLogBuilder builder,
                                            NotificationViewedInt notificationViewed,
                                            boolean isRadd) {
        if (isRadd) {
            return builder;
        }

        NotificationViewActorInfo actorInfo = notificationViewed.getActorInfo();
        DelegateInfoInt delegateInfo = notificationViewed.getDelegateInfo();
        if (actorInfo != null) {
            putIfPresent(builder, MDCUtils.MDC_CX_ID_KEY, actorInfo.getCxId());
            putIfPresent(builder, MDCUtils.MDC_PN_CX_TYPE_KEY, actorInfo.getCxType());
            putIfPresent(builder, MDCUtils.MDC_PN_UID_KEY, actorInfo.getUid());
        } else if (delegateInfo != null) {
            // Events already queued before rollout only carry the delegate context.
            putIfPresent(builder, MDCUtils.MDC_CX_ID_KEY, delegateInfo.getInternalId());
            putIfPresent(builder, MDCUtils.MDC_PN_CX_TYPE_KEY,
                    delegateInfo.getDelegateType() != null ? delegateInfo.getDelegateType().getValue() : null);
            putIfPresent(builder, MDCUtils.MDC_PN_UID_KEY, delegateInfo.getOperatorUuid());
        }

        return builder;
    }

    private static void putIfPresent(PnAuditLogBuilder builder, String key, String value) {
        if (value != null) {
            builder.mdcEntry(key, value);
        }
    }
}
