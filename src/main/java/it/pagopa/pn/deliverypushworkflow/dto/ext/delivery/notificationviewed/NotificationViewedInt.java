package it.pagopa.pn.deliverypushworkflow.dto.ext.delivery.notificationviewed;

import it.pagopa.pn.api.dto.events.NotificationViewActorInfo;
import it.pagopa.pn.deliverypushworkflow.dto.mandate.DelegateInfoInt;
import it.pagopa.pn.deliverypushworkflow.dto.radd.RaddInfo;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Builder
@Getter
public class NotificationViewedInt {
    String iun;
    Integer recipientIndex;
    DelegateInfoInt delegateInfo;
    NotificationViewActorInfo actorInfo;
    Instant viewedDate;
    RaddInfo raddInfo;
    String sourceChannel;
    String sourceChannelDetails;
}
