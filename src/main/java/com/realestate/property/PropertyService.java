package com.realestate.property;

import com.realestate.integration.onoffice.OnOfficeClient;
import com.realestate.integration.onoffice.OnOfficeException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PropertyService {

    private static final Logger log = LoggerFactory.getLogger(PropertyService.class);

    private final PropertyRepository propertyRepository;
    private final OnOfficeClient onOfficeClient;

    public PropertyService(PropertyRepository propertyRepository, OnOfficeClient onOfficeClient) {
        this.propertyRepository = propertyRepository;
        this.onOfficeClient = onOfficeClient;
    }

    /**
     * Saves the property to Postgres first (DB-first pattern).
     * Then attempts to sync to onOffice. If onOffice is unavailable the
     * property remains as DRAFT and can be retried via {@link #syncToOnOffice(Long)}.
     */
    public PropertyResponse createProperty(PropertyRequest request) {
        Property property = new Property();
        applyRequest(property, request);
        property = propertyRepository.save(property);
        log.info("Property saved locally with id={}, status=DRAFT", property.getId());

        property = attemptOnOfficeSync(property);
        return PropertyResponse.from(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> getAllProperties() {
        return propertyRepository.findAll()
                .stream()
                .map(PropertyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getProperty(Long id) {
        return PropertyResponse.from(findById(id));
    }

    public PropertyResponse updateProperty(Long id, PropertyRequest request) {
        Property property = findById(id);
        applyRequest(property, request);
        property = propertyRepository.save(property);
        log.info("Property id={} updated locally", property.getId());
        return PropertyResponse.from(property);
    }

    public PropertyResponse syncToOnOffice(Long id) {
        Property property = findById(id);
        property = attemptOnOfficeSync(property);
        return PropertyResponse.from(property);
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + id));
    }

    private void applyRequest(Property property, PropertyRequest request) {
        property.setTermin(request.termin());
        property.setImmobilienberater(request.immobilienberater());
        property.setHerkunft(request.herkunft());
        property.setName1(request.name1());
        property.setAdresseobjekt(request.adresseobjekt());
        property.setTelefon1(request.telefon1());
        property.setEmail(request.email());
        property.setAnzahlEigentuemer(request.anzahlEigentuemer());
        property.setVerwaltung(request.verwaltung());
        property.setWurdedieimmobilie(request.wurdedieimmobilie());
        property.setLiegtbereits(request.liegtbereits());
        property.setPreisvorstellung(request.preisvorstellung());
        property.setStellplatz(request.stellplatz());
        property.setEinbaukuche(request.einbaukuche());
        property.setObjektart(request.objektart());
        property.setBaujahr(request.baujahr());
        property.setWohnflache(request.wohnflache());
        property.setAnzahizimmer(request.anzahizimmer());
        property.setNutzflache(request.nutzflache());
        property.setDenkmalschutz(request.denkmalschutz());
        property.setNutzungsart(request.nutzungsart());
        property.setGrundstuckgrosse(request.grundstuckgrosse());
        property.setBezugmoglichab(request.bezugmoglichab());
        property.setBauweise(request.bauweise());
        property.setAussenfassade(request.aussenfassade());
        property.setWarmedammung(request.warmedammung());
        property.setBaustil(request.baustil());
        property.setKeller(request.keller());
        property.setZustand(request.zustand());
        property.setElektrikausbaujahr(request.elektrikausbaujahr());
        property.setBalkonanzahl(request.balkonanzahl());
        property.setFischalter(request.fischalter());
        property.setEtage(request.etage());
        property.setEtagenzahigesamt(request.etagenzahigesamt());
        property.setAnzahiwohneinheiten(request.anzahiwohneinheiten());
        property.setWohneinheiten(request.wohneinheiten());
        property.setPersonenuafzug(request.personenuafzug());
        property.setGarage(request.garage());
        property.setGemeinschaftliche(request.gemeinschaftliche());
        property.setErbbaurecht(request.erbbaurecht());
        property.setHeizung(request.heizung());
        property.setBefeuereng(request.befeuereng());
        property.setWarmwasserversorgung(request.warmwasserversorgung());
        property.setBadmitfenster(request.badmitfenster());
        property.setAnzahlbadezimmer(request.anzahlbadezimmer());
        property.setWc(request.wc());
        property.setAussenstellplatz(request.aussenstellplatz());
        property.setBoden(request.boden());
        property.setFenster(request.fenster());
        property.setInnenturen(request.innenturen());
        property.setKuchemitfenster(request.kuchemitfenster());
        property.setBetreuteswohnen(request.betreuteswohnen());
        property.setSeniorengerechtes(request.seniorengerechtes());
        property.setRollstuhlgerecht(request.rollstuhlgerecht());
        property.setKabelanschluss(request.kabelanschluss());
        property.setTeilung(request.teilung());
        property.setLage(request.lage());
        property.setInfrastruktur(request.infrastruktur());
        property.setVerkehr(request.verkehr());
        property.setAutobahnauffahrt(request.autobahnauffahrt());
        property.setHaltestelle(request.haltestelle());
        property.setAbsprachemitihnen(request.absprachemitihnen());
    }

    private Property attemptOnOfficeSync(Property property) {
        try {
            String onOfficeId = onOfficeClient.createEstate(property);
            property.setOnOfficeId(onOfficeId);
            property.setStatus(PropertyStatus.SYNCED_TO_ONOFFICE);
            property = propertyRepository.save(property);
            log.info("Property id={} synced to onOffice, onOfficeId={}", property.getId(), onOfficeId);
        } catch (OnOfficeException e) {
            log.warn("onOffice sync failed for property id={}: {}. Property stays as DRAFT.", property.getId(), e.getMessage());
        }
        return property;
    }
}

