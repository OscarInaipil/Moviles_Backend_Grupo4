package com.example.dymcyber.model;

public class EvaluacionDetalleDto {

	private Long id;
	private String evaluadoraId;
	private String nombreEvaluadora;
	private Integer notaLiderazgo;
	private Integer notaTrayectoria;
	private Integer notaImpacto;
	private Integer notaInnovacion;
	private Double puntajePromedio;
	private String observaciones;
	private Long fechaEvaluacion;

	public EvaluacionDetalleDto() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEvaluadoraId() {
		return evaluadoraId;
	}

	public void setEvaluadoraId(String evaluadoraId) {
		this.evaluadoraId = evaluadoraId;
	}

	public String getNombreEvaluadora() {
		return nombreEvaluadora;
	}

	public void setNombreEvaluadora(String nombreEvaluadora) {
		this.nombreEvaluadora = nombreEvaluadora;
	}

	public Integer getNotaLiderazgo() {
		return notaLiderazgo;
	}

	public void setNotaLiderazgo(Integer notaLiderazgo) {
		this.notaLiderazgo = notaLiderazgo;
	}

	public Integer getNotaTrayectoria() {
		return notaTrayectoria;
	}

	public void setNotaTrayectoria(Integer notaTrayectoria) {
		this.notaTrayectoria = notaTrayectoria;
	}

	public Integer getNotaImpacto() {
		return notaImpacto;
	}

	public void setNotaImpacto(Integer notaImpacto) {
		this.notaImpacto = notaImpacto;
	}

	public Integer getNotaInnovacion() {
		return notaInnovacion;
	}

	public void setNotaInnovacion(Integer notaInnovacion) {
		this.notaInnovacion = notaInnovacion;
	}

	public Double getPuntajePromedio() {
		return puntajePromedio;
	}

	public void setPuntajePromedio(Double puntajePromedio) {
		this.puntajePromedio = puntajePromedio;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public Long getFechaEvaluacion() {
		return fechaEvaluacion;
	}

	public void setFechaEvaluacion(Long fechaEvaluacion) {
		this.fechaEvaluacion = fechaEvaluacion;
	}
}
