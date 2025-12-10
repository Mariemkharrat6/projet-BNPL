package com.bnpl.soap.service;

import com.bnpl.soap.service.EligibiliteResponse;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(name = "EligibiliteService", targetNamespace = "http://soap.bnpl.com/")
public interface IEligibiliteService {

    /**
     * Vérifie l'éligibilité d'un utilisateur au crédit BNPL
     */
    @WebMethod
    EligibiliteResponse verifierEligibilite(
            @WebParam(name = "userId") Long userId,
            @WebParam(name = "email") String email,
            @WebParam(name = "fullName") String fullName,
            @WebParam(name = "phoneNumber") String phoneNumber,
            @WebParam(name = "requestedAmount") double requestedAmount,
            @WebParam(name = "authToken") String authToken
    );

    /**
     * Calcule la limite de crédit pour un utilisateur
     */
    @WebMethod
    double calculerLimiteCredit(
            @WebParam(name = "userId") Long userId,
            @WebParam(name = "authToken") String authToken
    );

    /**
     * Vérifie le statut d'éligibilité d'un utilisateur existant
     */
    @WebMethod
    EligibiliteResponse verifierStatutEligibilite(
            @WebParam(name = "userId") Long userId,
            @WebParam(name = "authToken") String authToken
    );
}
