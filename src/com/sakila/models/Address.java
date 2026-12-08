package com.sakila.models;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Address extends Entity {

    /** Columna <code>address_id</code>. */
    private Integer addressId;
    /** Columna <code>address</code>. */
    private String address;
    /** Columna <code>address2</code>. */
    private String address2;
    /** Columna <code>district</code>. */
    private String district;
    /** Columna <code>city_id</code> (llave foránea: objeto City). */
    private City city;
    /** Columna <code>postal_code</code>. */
    private String postalCode;
    /** Columna <code>phone</code>. */
    private String phone;

    /** Constructor vacío. */
    public Address() {
    }

    /**
     * Constructor completo.
     *
     * @param addressId ID
     * @param address Dirección
     * @param address2 Dirección 2 (opcional)
     * @param district Distrito/Provincia
     * @param city Ciudad
     * @param postalCode Código postal (opcional)
     * @param phone Teléfono
     */
    public Address(Integer addressId, String address, String address2, String district, City city, String postalCode, String phone) {
        this.addressId = addressId;
        this.address = address;
        this.address2 = address2;
        this.district = district;
        this.city = city;
        this.postalCode = postalCode;
        this.phone = phone;
    }

    /**
     * Obtiene ID.
     *
     * @return ID
     */
    public Integer getAddressId() {
        return addressId;
    }

    /**
     * Asigna ID.
     *
     * @param addressId nuevo valor
     */
    public void setAddressId(Integer addressId) {
        this.addressId = addressId;
    }

    /**
     * Obtiene Dirección.
     *
     * @return Dirección
     */
    public String getAddress() {
        return address;
    }

    /**
     * Asigna Dirección.
     *
     * @param address nuevo valor
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Obtiene Dirección 2 (opcional).
     *
     * @return Dirección 2 (opcional)
     */
    public String getAddress2() {
        return address2;
    }

    /**
     * Asigna Dirección 2 (opcional).
     *
     * @param address2 nuevo valor
     */
    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    /**
     * Obtiene Distrito/Provincia.
     *
     * @return Distrito/Provincia
     */
    public String getDistrict() {
        return district;
    }

    /**
     * Asigna Distrito/Provincia.
     *
     * @param district nuevo valor
     */
    public void setDistrict(String district) {
        this.district = district;
    }

    /**
     * Obtiene Ciudad.
     *
     * @return Ciudad
     */
    public City getCity() {
        return city;
    }

    /**
     * Asigna Ciudad.
     *
     * @param city nuevo valor
     */
    public void setCity(City city) {
        this.city = city;
    }

    /**
     * Obtiene Código postal (opcional).
     *
     * @return Código postal (opcional)
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Asigna Código postal (opcional).
     *
     * @param postalCode nuevo valor
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /**
     * Obtiene Teléfono.
     *
     * @return Teléfono
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Asigna Teléfono.
     *
     * @param phone nuevo valor
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public Object[] keyValues() {
        return new Object[]{addressId};
    }

    @Override
    public String getLabel() {
        return address + ", " + district + ", " + (city == null ? "?" : city.getName());
    }

    @Override
    protected Map<String, Object> fields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("address_id", addressId);
        m.put("address", address);
        m.put("address2", address2);
        m.put("district", district);
        m.put("city_id", idOf(city));
        m.put("city", city == null ? null : city.getLabel());
        m.put("postal_code", postalCode);
        m.put("phone", phone);
        return m;
    }

    @Override
    public List<Entity> references() {
        List<Entity> r = new ArrayList<>();
        if (city != null) {
            r.add(city);
        }
        return r;
    }
}
