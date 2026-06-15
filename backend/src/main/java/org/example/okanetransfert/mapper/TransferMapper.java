package org.example.okanetransfert.mapper;

import org.example.okanetransfert.dto.response.TransferResponseDTO;
import org.example.okanetransfert.entity.Transfer;

public class TransferMapper {

    public static TransferResponseDTO toDTO(Transfer transfer) {

        if (transfer == null) return null;

        return TransferResponseDTO.builder()
                .id(transfer.getId())
                .payoutCode(transfer.getPayoutCode())
                .sentAmount(transfer.getSentAmount())
                .receivedAmount(transfer.getReceivedAmount())
                .cost(transfer.getCost())
                .appliedRate(transfer.getAppliedRate())
                .status(transfer.getStatus())
                .payoutMethod(transfer.getPayoutMethod())
                .createdAt(transfer.getCreatedAt())
                .expiredAt(transfer.getExpiredAt())
                .paidAt(transfer.getPaidAt())

                .sendingCurrency(
                        transfer.getSendingCurrency() != null
                                ? transfer.getSendingCurrency().getCode()
                                : null
                )
                .receivedCurrency(
                        transfer.getReceivedCurrency() != null
                                ? transfer.getReceivedCurrency().getCode()
                                : null
                )

                .senderName(
                        transfer.getSender() != null
                                ? transfer.getSender().getFirstName() + " " + transfer.getSender().getLastName()
                                : null
                )
                .senderCin(
                        transfer.getSender() != null
                                ? transfer.getSender().getCin()
                                : null
                )

                .beneficiaryName(
                        transfer.getBeneficiary() != null
                                ? transfer.getBeneficiary().getFirstName() + " " + transfer.getBeneficiary().getLastName()
                                : null
                )
                .beneficiaryCin(
                        transfer.getBeneficiary() != null
                                ? transfer.getBeneficiary().getCin()
                                : null
                )

                .agentName(
                        transfer.getAgent() != null
                                ? transfer.getAgent().getFirstName() + " " + transfer.getAgent().getLastName()
                                : null
                )
                .corridorLabel(buildCorridorLabel(transfer))

                .build();
    }

    public static String buildCorridorLabelPublic(Transfer transfer) {
        return buildCorridorLabel(transfer);
    }

    private static String buildCorridorLabel(Transfer transfer) {
        if (transfer.getPricingGrid() == null || transfer.getPricingGrid().getCorridor() == null) {
            return null;
        }

        var corridor = transfer.getPricingGrid().getCorridor();
        var source = corridor.getSourceCountry() != null ? corridor.getSourceCountry().getName() : "";
        var destination = corridor.getDestinationCountry() != null ? corridor.getDestinationCountry().getName() : "";

        return source + " -> " + destination;
    }
}
