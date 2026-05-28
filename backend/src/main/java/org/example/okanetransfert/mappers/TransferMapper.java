package org.example.okanetransfert.mappers;

import org.example.okanetransfert.dtos.transfer.TransferResponseDTO;
import org.example.okanetransfert.entities.Transfer;

public class TransferMapper {

    public static TransferResponseDTO toDTO(Transfer transfer) {

        if (transfer == null) return null;

        return TransferResponseDTO.builder()
                .id(transfer.getId())
                .payoutCode(transfer.getPayoutCode())
                .sentAmount(transfer.getSentAmount())
                .receivedAmount(transfer.getReceivedAmount())
                .cost(transfer.getCost())
                .status(transfer.getStatus())
                .payoutMethod(transfer.getPayoutMethod())
                .createdAt(transfer.getCreatedAt())
                .expiredAt(transfer.getExpiredAt())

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

                .beneficiaryName(
                        transfer.getBeneficiary() != null
                                ? transfer.getBeneficiary().getFirstName() + " " + transfer.getBeneficiary().getLastName()
                                : null
                )

                .agentName(
                        transfer.getAgent() != null
                                ? transfer.getAgent().getFirstName() + " " + transfer.getAgent().getLastName()
                                : null
                )

                .build();
    }
}