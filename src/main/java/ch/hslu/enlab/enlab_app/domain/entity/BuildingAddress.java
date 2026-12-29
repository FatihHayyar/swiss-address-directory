package ch.hslu.enlab.enlab_app.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "building_address")
public class BuildingAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "egaid")
    private Integer egaid;

    @Column(length = 255)
    private String street;

    @Column(name = "house_number")
    private String houseNumber;

    @Column(length = 50)
    private String zipCode;

    @Column(length = 100)
    private String city;

    @Column(name = "canton")
    private String canton;

    @Column(name = "bfs_nr")
    private Integer bfsNr;

    public BuildingAddress() {
    }

    public BuildingAddress(Integer egaid, String street, String houseNumber,
                           String zipCode, String city, String canton, Integer bfsNr) {
        this.egaid = egaid;
        this.street = street;
        this.houseNumber = houseNumber;
        this.zipCode = zipCode;
        this.city = city;
        this.canton = canton;
        this.bfsNr = bfsNr;
    }

    public Long getId() {
        return id;
    }

    public Integer getEgaid() {
        return egaid;
    }

    public void setEgaid(Integer egaid) {
        this.egaid = egaid;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCanton() {
        return canton;
    }

    public void setCanton(String canton) {
        this.canton = canton;
    }

    public Integer getBfsNr() {
        return bfsNr;
    }

    public void setBfsNr(Integer bfsNr) {
        this.bfsNr = bfsNr;
    }
}