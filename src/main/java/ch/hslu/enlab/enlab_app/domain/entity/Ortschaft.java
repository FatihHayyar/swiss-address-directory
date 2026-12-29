package ch.hslu.enlab.enlab_app.domain.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ortschaft")
public class Ortschaft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ortschaftsname", nullable = false)
    private String ortschaftsname;

    @Column(name = "plz4", nullable = false, length = 4)
    private String plz4;

    @Column(name = "zusatzziffer", nullable = false)
    private Integer zusatzziffer;

    @Column(name = "zip_id", nullable = false)
    private Integer zipId;

    @Column(name = "bfs_nr", nullable = false)
    private Integer bfsNr;

    @Column(name = "adressenanteil", length = 20)
    private String adressenanteil;

    @Column(name = "ostkoordinate", nullable = false, precision = 12, scale = 10)
    private BigDecimal ostkoordinate;

    @Column(name = "nordkoordinate", nullable = false, precision = 12, scale = 10)
    private BigDecimal nordkoordinate;

    @Column(name = "gueltig_ab", nullable = false)
    private LocalDate gueltigAb;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bfs_nr", insertable = false, updatable = false)
    private Gemeinde gemeinde;

    public Ortschaft() {
    }

    public Gemeinde getGemeinde() {
        return gemeinde;
    }

    public Long getId() {
        return id;
    }

    public String getOrtschaftsname() {
        return ortschaftsname;
    }

    public void setOrtschaftsname(String ortschaftsname) {
        this.ortschaftsname = ortschaftsname;
    }

    public String getPlz4() {
        return plz4;
    }

    public void setPlz4(String plz4) {
        this.plz4 = plz4;
    }

    public Integer getZusatzziffer() {
        return zusatzziffer;
    }

    public void setZusatzziffer(Integer zusatzziffer) {
        this.zusatzziffer = zusatzziffer;
    }

    public Integer getZipId() {
        return zipId;
    }

    public void setZipId(Integer zipId) {
        this.zipId = zipId;
    }

    public Integer getBfsNr() {
        return bfsNr;
    }

    public void setBfsNr(Integer bfsNr) {
        this.bfsNr = bfsNr;
    }

    public String getAdressenanteil() {
        return adressenanteil;
    }

    public void setAdressenanteil(String adressenanteil) {
        this.adressenanteil = adressenanteil;
    }

    public BigDecimal getOstkoordinate() {
        return ostkoordinate;
    }

    public void setOstkoordinate(BigDecimal ostkoordinate) {
        this.ostkoordinate = ostkoordinate;
    }

    public BigDecimal getNordkoordinate() {
        return nordkoordinate;
    }

    public void setNordkoordinate(BigDecimal nordkoordinate) {
        this.nordkoordinate = nordkoordinate;
    }

    public LocalDate getGueltigAb() {
        return gueltigAb;
    }

    public void setGueltigAb(LocalDate gueltigAb) {
        this.gueltigAb = gueltigAb;
    }
}