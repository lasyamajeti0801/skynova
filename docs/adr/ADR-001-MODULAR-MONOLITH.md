# ADR-001: Modular Monolith Backend Architecture

## Status
Accepted

## Context
SkyNova spans 32 aviation, passenger, and ground-operations domains that share transactional consistency boundaries (inventory, PNR locks, payment ledger, Flyway schema).

## Decision
Structure the Spring Boot backend as a domain-partitioned modular monolith (`com.airline.<domain>`) with explicit service interfaces and package-scoped repositories.
