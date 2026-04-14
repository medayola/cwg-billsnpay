package com.app.base.notificationmanager.dto;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import com.cwg.billsnpay.dto.domain.SentNotificationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Jul 08, 2015 3:48 PM
 */
@Data
@Builder
@AllArgsConstructor
public class GenericMailDto implements Serializable {


	private static final long serialVersionUID = 376351040587375728L;

	//    @JsonProperty(value = "MessageId")
	private String messageId;

	@Valid
	@NotEmpty(message = "notEmpty.genericMailDto.emailRecipient")
	private List<String> emailRecipients;

	private SentNotificationDto sentNotificationDto;

	@NotEmpty
	private String emailBody;

	@NotEmpty
	private String emailSubject;

	private String countryId;

	private Object extraObject;

	private AppConstant.NotificationTemplateType notificationTemplateType;

	@Override
	public String toString() {
		return "GenericMailDto{" +
				"messageId='" + messageId + '\'' +
				", emailRecipients=" + emailRecipients +
				", sentNotificationDto=" + sentNotificationDto +
				", emailBody='" + emailBody + '\'' +
				", emailSubject='" + emailSubject + '\'' +
				", countryId='" + countryId + '\'' +
				", extraObject=" + extraObject +
				", notificationTemplateType=" + notificationTemplateType +
				'}';
	}
}
