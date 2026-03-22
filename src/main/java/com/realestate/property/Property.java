package com.realestate.property;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Mirrors the fields from the Objekterfassung WordPress form at
 * https://traumimmobilien-projekt.de/objekterfassung/
 *
 * Field names intentionally match the HTML form's name= attributes so that
 * the mapping to onOffice and to the PDF template is unambiguous.
 */
@Entity
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Internal / agent fields ───────────────────────────────────────────
    /** Termin (appointment date string, free text) */
    private String termin;

    /** Immobilienberater — the agent's name */
    private String immobilienberater;

    /** Herkunft / Tippgeber — lead source */
    private String herkunft;

    /** Name des Eigentümers / Kontaktperson */
    private String name1;

    /** Adresse des Objekts (single combined string as entered in the form) */
    @Column(nullable = false)
    private String adresseobjekt;

    /** Telefon Privat */
    private String telefon1;

    /** E-Mail des Eigentümers */
    private String email;

    /** Anzahl Eigentümer */
    private Integer anzahlEigentuemer;

    /** Verwaltung */
    private String verwaltung;

    /** Wurde die Immobilie bereits auf dem Markt angeboten? */
    private String wurdedieimmobilie;

    /** Liegt bereits ein Energieausweis vor? */
    private String liegtbereits;

    // ── Pricing ───────────────────────────────────────────────────────────
    /** Preisvorstellung des Eigentümers */
    @Column(precision = 12, scale = 2)
    private BigDecimal preisvorstellung;

    /** Preis inkl. Stellplatz */
    @Column(precision = 12, scale = 2)
    private BigDecimal stellplatz;

    /** Preis inkl. Einbauküche */
    @Column(precision = 12, scale = 2)
    private BigDecimal einbaukuche;

    // ── Object type & basic facts ─────────────────────────────────────────
    /** Objektart (e.g. Wohnung, Haus, Grundstück) */
    private String objektart;

    /** Baujahr */
    private Integer baujahr;

    /** Wohnfläche m² */
    private Double wohnflache;

    /** Anzahl Zimmer */
    private Double anzahizimmer;

    /** Nutzfläche m² */
    private Double nutzflache;

    /** Denkmalschutz (ja/nein/free text) */
    private String denkmalschutz;

    /** Nutzungsart */
    private String nutzungsart;

    /** Grundstücksgröße m² */
    private Double grundstuckgrosse;

    /** Bezug möglich ab */
    private String bezugmoglichab;

    // ── Construction ──────────────────────────────────────────────────────
    private String bauweise;
    private String aussenfassade;
    private String warmedammung;
    private String baustil;
    private String keller;

    // ── Condition ─────────────────────────────────────────────────────────
    private String zustand;

    /** Elektrik aus Baujahr */
    private Integer elektrikausbaujahr;

    // ── Unit details ──────────────────────────────────────────────────────
    /** Balkon Anzahl */
    private Integer balkonanzahl;

    /** FI-Schalter */
    private String fischalter;

    /** Etage der Einheit */
    private Integer etage;

    /** Etagenzahl gesamt */
    private Integer etagenzahigesamt;

    /** Anzahl Wohneinheiten gesamt */
    private Integer anzahiwohneinheiten;

    /** Wohneinheiten monatlich */
    private String wohneinheiten;

    /** Personenaufzug */
    private String personenuafzug;

    /** Garage */
    private String garage;

    /** Gemeinschaftliche Nutzung */
    private String gemeinschaftliche;

    /** Erbbaurecht */
    private String erbbaurecht;

    // ── Heating & energy ─────────────────────────────────────────────────
    private String heizung;
    private String befeuereng;
    private String warmwasserversorgung;

    // ── Interior ──────────────────────────────────────────────────────────
    private String badmitfenster;
    private Integer anzahlbadezimmer;
    private String wc;
    private String aussenstellplatz;
    private String boden;

    @Column(columnDefinition = "TEXT")
    private String fenster;

    private String innenturen;
    private String kuchemitfenster;

    // ── Accessibility ─────────────────────────────────────────────────────
    private String betreuteswohnen;
    private String seniorengerechtes;
    private String rollstuhlgerecht;
    private String kabelanschluss;
    private String teilung;

    // ── Location ──────────────────────────────────────────────────────────
    private String lage;

    @Column(columnDefinition = "TEXT")
    private String infrastruktur;

    private String verkehr;

    /** Fahrminuten bis zur nächsten Autobahnauffahrt */
    private Integer autobahnauffahrt;

    /** Fußminuten bis zum nächsten ÖPNV-Haltestelle */
    private Integer haltestelle;

    /** Absprache mit Ihnen / dem Mieter für Fotos */
    @Column(columnDefinition = "TEXT")
    private String absprachemitihnen;

    // ── Workflow ──────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PropertyStatus status = PropertyStatus.DRAFT;

    /** External ID assigned by onOffice after a successful sync */
    private String onOfficeId;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    // ── Getters & setters ─────────────────────────────────────────────────

    public Long getId() { return id; }

    public String getTermin() { return termin; }
    public void setTermin(String termin) { this.termin = termin; }

    public String getImmobilienberater() { return immobilienberater; }
    public void setImmobilienberater(String immobilienberater) { this.immobilienberater = immobilienberater; }

    public String getHerkunft() { return herkunft; }
    public void setHerkunft(String herkunft) { this.herkunft = herkunft; }

    public String getName1() { return name1; }
    public void setName1(String name1) { this.name1 = name1; }

    public String getAdresseobjekt() { return adresseobjekt; }
    public void setAdresseobjekt(String adresseobjekt) { this.adresseobjekt = adresseobjekt; }

    /** Alias used by DocumentService / PDF filling */
    public String getAddress() { return adresseobjekt; }

    public String getTelefon1() { return telefon1; }
    public void setTelefon1(String telefon1) { this.telefon1 = telefon1; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getAnzahlEigentuemer() { return anzahlEigentuemer; }
    public void setAnzahlEigentuemer(Integer anzahlEigentuemer) { this.anzahlEigentuemer = anzahlEigentuemer; }

    public String getVerwaltung() { return verwaltung; }
    public void setVerwaltung(String verwaltung) { this.verwaltung = verwaltung; }

    public String getWurdedieimmobilie() { return wurdedieimmobilie; }
    public void setWurdedieimmobilie(String w) { this.wurdedieimmobilie = w; }

    public String getLiegtbereits() { return liegtbereits; }
    public void setLiegtbereits(String l) { this.liegtbereits = l; }

    public BigDecimal getPreisvorstellung() { return preisvorstellung; }
    public void setPreisvorstellung(BigDecimal preisvorstellung) { this.preisvorstellung = preisvorstellung; }

    public BigDecimal getStellplatz() { return stellplatz; }
    public void setStellplatz(BigDecimal stellplatz) { this.stellplatz = stellplatz; }

    public BigDecimal getEinbaukuche() { return einbaukuche; }
    public void setEinbaukuche(BigDecimal einbaukuche) { this.einbaukuche = einbaukuche; }

    public String getObjektart() { return objektart; }
    public void setObjektart(String objektart) { this.objektart = objektart; }

    public Integer getBaujahr() { return baujahr; }
    public void setBaujahr(Integer baujahr) { this.baujahr = baujahr; }

    public Double getWohnflache() { return wohnflache; }
    public void setWohnflache(Double wohnflache) { this.wohnflache = wohnflache; }

    public Double getAnzahizimmer() { return anzahizimmer; }
    public void setAnzahizimmer(Double anzahizimmer) { this.anzahizimmer = anzahizimmer; }

    public Double getNutzflache() { return nutzflache; }
    public void setNutzflache(Double nutzflache) { this.nutzflache = nutzflache; }

    public String getDenkmalschutz() { return denkmalschutz; }
    public void setDenkmalschutz(String denkmalschutz) { this.denkmalschutz = denkmalschutz; }

    public String getNutzungsart() { return nutzungsart; }
    public void setNutzungsart(String nutzungsart) { this.nutzungsart = nutzungsart; }

    public Double getGrundstuckgrosse() { return grundstuckgrosse; }
    public void setGrundstuckgrosse(Double grundstuckgrosse) { this.grundstuckgrosse = grundstuckgrosse; }

    public String getBezugmoglichab() { return bezugmoglichab; }
    public void setBezugmoglichab(String bezugmoglichab) { this.bezugmoglichab = bezugmoglichab; }

    public String getBauweise() { return bauweise; }
    public void setBauweise(String bauweise) { this.bauweise = bauweise; }

    public String getAussenfassade() { return aussenfassade; }
    public void setAussenfassade(String aussenfassade) { this.aussenfassade = aussenfassade; }

    public String getWarmedammung() { return warmedammung; }
    public void setWarmedammung(String warmedammung) { this.warmedammung = warmedammung; }

    public String getBaustil() { return baustil; }
    public void setBaustil(String baustil) { this.baustil = baustil; }

    public String getKeller() { return keller; }
    public void setKeller(String keller) { this.keller = keller; }

    public String getZustand() { return zustand; }
    public void setZustand(String zustand) { this.zustand = zustand; }

    public Integer getElektrikausbaujahr() { return elektrikausbaujahr; }
    public void setElektrikausbaujahr(Integer elektrikausbaujahr) { this.elektrikausbaujahr = elektrikausbaujahr; }

    public Integer getBalkonanzahl() { return balkonanzahl; }
    public void setBalkonanzahl(Integer balkonanzahl) { this.balkonanzahl = balkonanzahl; }

    public String getFischalter() { return fischalter; }
    public void setFischalter(String fischalter) { this.fischalter = fischalter; }

    public Integer getEtage() { return etage; }
    public void setEtage(Integer etage) { this.etage = etage; }

    public Integer getEtagenzahigesamt() { return etagenzahigesamt; }
    public void setEtagenzahigesamt(Integer etagenzahigesamt) { this.etagenzahigesamt = etagenzahigesamt; }

    public Integer getAnzahiwohneinheiten() { return anzahiwohneinheiten; }
    public void setAnzahiwohneinheiten(Integer anzahiwohneinheiten) { this.anzahiwohneinheiten = anzahiwohneinheiten; }

    public String getWohneinheiten() { return wohneinheiten; }
    public void setWohneinheiten(String wohneinheiten) { this.wohneinheiten = wohneinheiten; }

    public String getPersonenuafzug() { return personenuafzug; }
    public void setPersonenuafzug(String personenuafzug) { this.personenuafzug = personenuafzug; }

    public String getGarage() { return garage; }
    public void setGarage(String garage) { this.garage = garage; }

    public String getGemeinschaftliche() { return gemeinschaftliche; }
    public void setGemeinschaftliche(String gemeinschaftliche) { this.gemeinschaftliche = gemeinschaftliche; }

    public String getErbbaurecht() { return erbbaurecht; }
    public void setErbbaurecht(String erbbaurecht) { this.erbbaurecht = erbbaurecht; }

    public String getHeizung() { return heizung; }
    public void setHeizung(String heizung) { this.heizung = heizung; }

    public String getBefeuereng() { return befeuereng; }
    public void setBefeuereng(String befeuereng) { this.befeuereng = befeuereng; }

    public String getWarmwasserversorgung() { return warmwasserversorgung; }
    public void setWarmwasserversorgung(String warmwasserversorgung) { this.warmwasserversorgung = warmwasserversorgung; }

    public String getBadmitfenster() { return badmitfenster; }
    public void setBadmitfenster(String badmitfenster) { this.badmitfenster = badmitfenster; }

    public Integer getAnzahlbadezimmer() { return anzahlbadezimmer; }
    public void setAnzahlbadezimmer(Integer anzahlbadezimmer) { this.anzahlbadezimmer = anzahlbadezimmer; }

    public String getWc() { return wc; }
    public void setWc(String wc) { this.wc = wc; }

    public String getAussenstellplatz() { return aussenstellplatz; }
    public void setAussenstellplatz(String aussenstellplatz) { this.aussenstellplatz = aussenstellplatz; }

    public String getBoden() { return boden; }
    public void setBoden(String boden) { this.boden = boden; }

    public String getFenster() { return fenster; }
    public void setFenster(String fenster) { this.fenster = fenster; }

    public String getInnenturen() { return innenturen; }
    public void setInnenturen(String innenturen) { this.innenturen = innenturen; }

    public String getKuchemitfenster() { return kuchemitfenster; }
    public void setKuchemitfenster(String kuchemitfenster) { this.kuchemitfenster = kuchemitfenster; }

    public String getBetreuteswohnen() { return betreuteswohnen; }
    public void setBetreuteswohnen(String betreuteswohnen) { this.betreuteswohnen = betreuteswohnen; }

    public String getSeniorengerechtes() { return seniorengerechtes; }
    public void setSeniorengerechtes(String seniorengerechtes) { this.seniorengerechtes = seniorengerechtes; }

    public String getRollstuhlgerecht() { return rollstuhlgerecht; }
    public void setRollstuhlgerecht(String rollstuhlgerecht) { this.rollstuhlgerecht = rollstuhlgerecht; }

    public String getKabelanschluss() { return kabelanschluss; }
    public void setKabelanschluss(String kabelanschluss) { this.kabelanschluss = kabelanschluss; }

    public String getTeilung() { return teilung; }
    public void setTeilung(String teilung) { this.teilung = teilung; }

    public String getLage() { return lage; }
    public void setLage(String lage) { this.lage = lage; }

    public String getInfrastruktur() { return infrastruktur; }
    public void setInfrastruktur(String infrastruktur) { this.infrastruktur = infrastruktur; }

    public String getVerkehr() { return verkehr; }
    public void setVerkehr(String verkehr) { this.verkehr = verkehr; }

    public Integer getAutobahnauffahrt() { return autobahnauffahrt; }
    public void setAutobahnauffahrt(Integer autobahnauffahrt) { this.autobahnauffahrt = autobahnauffahrt; }

    public Integer getHaltestelle() { return haltestelle; }
    public void setHaltestelle(Integer haltestelle) { this.haltestelle = haltestelle; }

    public String getAbsprachemitihnen() { return absprachemitihnen; }
    public void setAbsprachemitihnen(String absprachemitihnen) { this.absprachemitihnen = absprachemitihnen; }

    public PropertyStatus getStatus() { return status; }
    public void setStatus(PropertyStatus status) { this.status = status; }

    public String getOnOfficeId() { return onOfficeId; }
    public void setOnOfficeId(String onOfficeId) { this.onOfficeId = onOfficeId; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
