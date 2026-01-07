package org.hibernate.boot.model.naming;

/**
 * Compatibility shim: Spring Boot 4 expects this class name to exist when applying
 * the default physical naming strategy. Provide a thin subclass delegating to the
 * standard implementation to satisfy runtime class loading when Hibernate
 * version in use doesn't provide this exact class.
 */
public class PhysicalNamingStrategySnakeCaseImpl extends PhysicalNamingStrategyStandardImpl {

}
