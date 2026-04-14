package com.cwg.billsnpay.service.main;

import com.cwg.billsnpay.domain.Biller;
import com.cwg.billsnpay.domain.BillerSettlement;
import com.cwg.billsnpay.dto.service.BillerSettlementBreakdownDto;
import com.cwg.billsnpay.dto.service.GenericServiceResponseDto;
import com.cwg.billsnpay.dto.service.PerformBillerSettlementDto;
import com.cwg.billsnpay.dto.service.SettlementReportDto;
import com.cwg.billsnpay.exception.CurrencyConversionRateNotFoundException;
import com.cwg.billsnpay.security.domain.XCurrentAppUserDto;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 24,2017 5:12 AM
 */
public interface XSettlementService {

    List<Biller> getValidT1BillerCandidates();

    void generateBillerSettlementRecord(Biller biller, ZonedDateTime beforeDate) throws
            CurrencyConversionRateNotFoundException;

    Optional<SettlementReportDto> generateSettlementReport(String settlementStatusId);

    List<BillerSettlement> getPendingBillerSettlements();

    GenericServiceResponseDto performBillerSettlement(PerformBillerSettlementDto performBillerSettlementDto,
                                                      XCurrentAppUserDto xCurrentAppUserDto);

    BillerSettlementBreakdownDto getSettlementTransactionBreakdown(BillerSettlement billerSettlement);
}
