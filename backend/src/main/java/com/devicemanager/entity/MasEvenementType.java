package com.devicemanager.entity;

/**
 * Type d'événement de vie d'une MAS, pour le journal et le rapport d'activité.
 */
public enum MasEvenementType {
    CREATION,
    MISE_EN_RESERVE,
    VENTE,
    DESTRUCTION,
    REMISE_EN_SERVICE,
    BON_DESTRUCTION;

    public static MasEvenementType fromStatut(MasStatut statut) {
        if (statut == null) {
            return REMISE_EN_SERVICE;
        }
        return switch (statut) {
            case UTILISEE -> REMISE_EN_SERVICE;
            case EN_RESERVE -> MISE_EN_RESERVE;
            case VENDUE -> VENTE;
            case DETRUITE -> DESTRUCTION;
        };
    }

    public String label() {
        return switch (this) {
            case CREATION -> "Création";
            case MISE_EN_RESERVE -> "Mise en réserve";
            case VENTE -> "Vente";
            case DESTRUCTION -> "Destruction";
            case REMISE_EN_SERVICE -> "Remise en service";
            case BON_DESTRUCTION -> "Bon de destruction";
        };
    }
}
