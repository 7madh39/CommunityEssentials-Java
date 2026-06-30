package org.cel;

public class Item {

	private String itemId;//رقم تعريفي للمادة
	private String name;//اسم المادة
	private String category;//تصنيف المادة زي انواع للماده
	private int quantityOnHand;//قديش الكمية الموجودة حاليًا

	public Item(String itemId, String name, String category, int quantityOnHand) {
		this.itemId = itemId;
		this.name = name;
		this.category = category;
		this.quantityOnHand = quantityOnHand;
	}

	public String getItemId() {
		return itemId;
	}

	public String getName() {
		return name;
	}

	public String getCategory() {
		return category;
	}

	public int getQuantityOnHand() {
		return quantityOnHand;
	}
}
/*
صار عندي:

Item ID = I001

اسمه Blanket

تصنيفه Blanket

الكمية 50

جاهز ينحط بالمخزون.*/