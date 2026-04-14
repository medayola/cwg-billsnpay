package com.cwg.billsnpay.config.jsr310;


import com.cwg.billsnpay.config.jsr310.JSR310DateConverters.DateToLocalDateTimeConverter;
import com.cwg.billsnpay.config.jsr310.JSR310DateConverters.DateToZonedDateTimeConverter;
import com.cwg.billsnpay.config.jsr310.JSR310DateConverters.LocalDateTimeToDateConverter;
import com.cwg.billsnpay.config.jsr310.JSR310DateConverters.ZonedDateTimeToDateConverter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
public final class JSR310PersistenceConverters {

	private JSR310PersistenceConverters() {
	}

	@Converter(autoApply = true)
	public static class LocalDateConverter implements AttributeConverter<LocalDate, java.sql.Date> {

		@Override
		public java.sql.Date convertToDatabaseColumn(LocalDate date) {
			return date == null ? null : java.sql.Date.valueOf(date);
		}

		@Override
		public LocalDate convertToEntityAttribute(java.sql.Date date) {
			return date == null ? null : date.toLocalDate();
		}
	}

	@Converter(autoApply = true)
	public static class ZonedDateTimeConverter implements AttributeConverter<ZonedDateTime, Date> {

		@Override
		public Date convertToDatabaseColumn(ZonedDateTime zonedDateTime) {
			return ZonedDateTimeToDateConverter.INSTANCE.convert(zonedDateTime);
		}

		@Override
		public ZonedDateTime convertToEntityAttribute(Date date) {
			return DateToZonedDateTimeConverter.INSTANCE.convert(date);
		}
	}

	@Converter(autoApply = true)
	public static class LocalDateTimeConverter implements AttributeConverter<LocalDateTime, Date> {

		@Override
		public Date convertToDatabaseColumn(LocalDateTime localDateTime) {
			return LocalDateTimeToDateConverter.INSTANCE.convert(localDateTime);
		}

		@Override
		public LocalDateTime convertToEntityAttribute(Date date) {
			return DateToLocalDateTimeConverter.INSTANCE.convert(date);
		}
	}
}
