package com.sunlightnote.domain.meal;

public class MealDto {
	private Long id;
	private String name;
	private Integer carbs;
	private Integer pro;
	private Integer fat;

	public MealDto() {
	}

	public MealDto(Long id, String name, Integer carbs, Integer pro, Integer fat) {
		super();
		this.id = id;
		this.name = name;
		this.carbs = carbs;
		this.pro = pro;
		this.fat = fat;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getCarbs() {
		return carbs;
	}

	public void setCarbs(Integer carbs) {
		this.carbs = carbs;
	}

	public Integer getPro() {
		return pro;
	}

	public void setPro(Integer pro) {
		this.pro = pro;
	}

	public Integer getFat() {
		return fat;
	}

	public void setFat(Integer fat) {
		this.fat = fat;
	}

}
