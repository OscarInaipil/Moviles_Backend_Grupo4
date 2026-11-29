package com.example.dymcyber.model;

import java.util.List;

public class ResultadoConsolidadoDto {

	private Long candidataId;
	private String nombre;
	private Double promedioFinal;
	private long evaluacionesRealizadas;
	private long totalEvaluadoras;
	private long faltanEvaluadoras;
	private List<EvaluacionDetalleDto> evaluaciones;

	public ResultadoConsolidadoDto() {
	}

	public Long getCandidataId() {
		return candidataId;
	}

	public void setCandidataId(Long candidataId) {
		this.candidataId = candidataId;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Double getPromedioFinal() {
		return promedioFinal;
	}

	public void setPromedioFinal(Double promedioFinal) {
		this.promedioFinal = promedioFinal;
	}

	public long getEvaluacionesRealizadas() {
		return evaluacionesRealizadas;
	}

	public void setEvaluacionesRealizadas(long evaluacionesRealizadas) {
		this.evaluacionesRealizadas = evaluacionesRealizadas;
	}

	public long getTotalEvaluadoras() {
		return totalEvaluadoras;
	}

	public void setTotalEvaluadoras(long totalEvaluadoras) {
		this.totalEvaluadoras = totalEvaluadoras;
	}

	public long getFaltanEvaluadoras() {
		return faltanEvaluadoras;
	}

	public void setFaltanEvaluadoras(long faltanEvaluadoras) {
		this.faltanEvaluadoras = faltanEvaluadoras;
	}

	public List<EvaluacionDetalleDto> getEvaluaciones() {
		return evaluaciones;
	}

	public void setEvaluaciones(List<EvaluacionDetalleDto> evaluaciones) {
		this.evaluaciones = evaluaciones;
	}
}
