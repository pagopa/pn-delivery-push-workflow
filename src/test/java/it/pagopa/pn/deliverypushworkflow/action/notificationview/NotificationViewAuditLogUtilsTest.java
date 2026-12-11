package it.pagopa.pn.deliverypushworkflow.action.notificationview;

import it.pagopa.pn.api.dto.events.NotificationViewActorInfo;
import it.pagopa.pn.commons.log.PnAuditLogBuilder;
import it.pagopa.pn.commons.log.PnAuditLogEvent;
import it.pagopa.pn.commons.log.PnAuditLogEventType;
import it.pagopa.pn.commons.utils.MDCUtils;
import it.pagopa.pn.deliverypushworkflow.dto.ext.datavault.RecipientTypeInt;
import it.pagopa.pn.deliverypushworkflow.dto.ext.delivery.notificationviewed.NotificationViewedInt;
import it.pagopa.pn.deliverypushworkflow.dto.mandate.DelegateInfoInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationViewAuditLogUtilsTest {
    @ParameterizedTest
    @EnumSource(RecipientTypeInt.class)
    void originalActorIsKeptInEveryAuditResult(RecipientTypeInt type) {
        NotificationViewedInt viewed = NotificationViewedInt.builder()
                .actorInfo(NotificationViewActorInfo.builder()
                        .cxId("actor").cxType(type.getValue()).uid("user").build())
                .build();

        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(builder(), viewed, false).build();

        assertEquals(Map.of(MDCUtils.MDC_CX_ID_KEY, "actor",
                MDCUtils.MDC_PN_CX_TYPE_KEY, type.getValue(),
                MDCUtils.MDC_PN_UID_KEY, "user"), event.getMdc());
        assertEquals(event.getMdc(), event.generateSuccess().getMdc());
        assertEquals(event.getMdc(), event.generateFailure("failure").getMdc());
        assertEquals(event.getMdc(), event.generateWarning("warning").getMdc());
    }

    @Test
    void actorContextTakesPrecedenceOverDelegateMetadata() {
        NotificationViewedInt viewed = NotificationViewedInt.builder()
                .actorInfo(NotificationViewActorInfo.builder().cxId("original").cxType("PG").uid("operator").build())
                .delegateInfo(DelegateInfoInt.builder().internalId("delegate").delegateType(RecipientTypeInt.PF).build())
                .build();

        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(builder(), viewed, false).build();

        assertEquals("original", event.getMdc().get(MDCUtils.MDC_CX_ID_KEY));
        assertEquals("operator", event.getMdc().get(MDCUtils.MDC_PN_UID_KEY));
    }

    @Test
    void oldDelegateEventStillProvidesItsActor() {
        NotificationViewedInt viewed = NotificationViewedInt.builder()
                .delegateInfo(DelegateInfoInt.builder()
                        .internalId("delegate").delegateType(RecipientTypeInt.PG).operatorUuid("operator").build())
                .build();

        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(builder(), viewed, false).build();

        assertEquals(Map.of(MDCUtils.MDC_CX_ID_KEY, "delegate",
                MDCUtils.MDC_PN_CX_TYPE_KEY, "PG",
                MDCUtils.MDC_PN_UID_KEY, "operator"), event.getMdc());
    }

    @Test
    void oldRecipientEventDoesNotInventAnActor() {
        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(
                builder(), NotificationViewedInt.builder().build(), false).build();

        assertTrue(event.getMdc().isEmpty());
    }

    @Test
    void absentUidRemainsAbsent() {
        NotificationViewedInt viewed = NotificationViewedInt.builder()
                .actorInfo(NotificationViewActorInfo.builder().cxId("organization").cxType("PG").build())
                .build();

        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(builder(), viewed, false).build();

        assertFalse(event.getMdc().containsKey(MDCUtils.MDC_PN_UID_KEY));
    }

    @Test
    void raddContextIsNotReplaced() {
        NotificationViewedInt viewed = NotificationViewedInt.builder()
                .actorInfo(NotificationViewActorInfo.builder().cxId("recipient").cxType("PF").build())
                .build();

        PnAuditLogEvent event = NotificationViewAuditLogUtils.enrichWithActor(
                builder().mdcEntry(MDCUtils.MDC_CX_ID_KEY, "radd"), viewed, true).build();

        assertEquals(Map.of(MDCUtils.MDC_CX_ID_KEY, "radd"), event.getMdc());
    }

    private PnAuditLogBuilder builder() {
        return new PnAuditLogBuilder().before(PnAuditLogEventType.AUD_NT_VIEW_RCP, "View notification");
    }
}
