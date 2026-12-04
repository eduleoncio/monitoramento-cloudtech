package br.com.cloudtech.models;

import java.time.LocalTime;

public record RegistroProducao(Long id, Long maquinaId, double consumoKw, LocalTime horarioAcionamento, int pecasProduzidas) { }
