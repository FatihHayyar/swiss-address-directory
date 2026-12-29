package ch.hslu.enlab.enlab_app.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "gemeinde")
public class Gemeinde {

    @Id
    @Column(name = "bfs_nr")
    private Integer bfsNr;

    @Column(name = "gemeindename", nullable = false)
    private String gemeindename;

    @Column(name = "kantonskuerzel", nullable = false, length = 20)
    private String kantonskuerzel;

    @Column(name = "sprache", nullable = false, length = 20)
    private String sprache;

    public Gemeinde() {
    }

    public Gemeinde(Integer bfsNr, String gemeindename, String kantonskuerzel, String sprache) {
        this.bfsNr = bfsNr;
        this.gemeindename = gemeindename;
        this.kantonskuerzel = kantonskuerzel;
        this.sprache = sprache;
    }

    public Integer getBfsNr() {
        return bfsNr;
    }

    public void setBfsNr(Integer bfsNr) {
        this.bfsNr = bfsNr;
    }

    public String getGemeindename() {
        return gemeindename;
    }

    public void setGemeindename(String gemeindename) {
        this.gemeindename = gemeindename;
    }

    public String getKantonskuerzel() {
        return kantonskuerzel;
    }

    public void setKantonskuerzel(String kantonskuerzel) {
        this.kantonskuerzel = kantonskuerzel;
    }

    public String getSprache() {
        return sprache;
    }

    public void setSprache(String sprache) {
        this.sprache = sprache;
    }
}