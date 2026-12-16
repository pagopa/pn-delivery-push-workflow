package it.pagopa.pn.deliverypushworkflow.utils;

import it.pagopa.pn.api.dto.events.NotificationViewActorInfo;
import it.pagopa.pn.commons.log.PnAuditLogBuilder;
import it.pagopa.pn.commons.utils.MDCUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuditLogUtils {
    public static final String SENSITIVE = "'Sensitive information'";

    private AuditLogUtils() {
    }

    public static PnAuditLogBuilder enrichWithActor(PnAuditLogBuilder builder, NotificationViewActorInfo actorInfo) {
        if (actorInfo != null) {
            putIfPresent(builder, MDCUtils.MDC_CX_ID_KEY, actorInfo.getCxId());
            putIfPresent(builder, MDCUtils.MDC_PN_CX_TYPE_KEY, actorInfo.getCxType());
            putIfPresent(builder, MDCUtils.MDC_PN_UID_KEY, actorInfo.getUid());
        }
        return builder;
    }

    private static void putIfPresent(PnAuditLogBuilder builder, String key, String value) {
        if (value != null) {
            builder.mdcEntry(key, value);
        }
    }
}
