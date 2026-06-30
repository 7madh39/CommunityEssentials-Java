package org.cel;

import java.util.ArrayList;

public class InventoryService {

	private ArrayList<Item> items;//قائمة بكل المواد الموجودة (Blanket, Heater …) مع الكمية
	private ArrayList<Donation> donations;//سجل بكل التبرعات اللي دخلت 

	public InventoryService() {//بدون هذا، القوائم بتكون null
		items = new ArrayList<>();
		donations = new ArrayList<>();
	}

	public void addItem(Item i) {//يضيف مادة مباشرة للمخزون
		items.add(i);
	}

	public void addDonation(Donation d) {//لما تجيك تبرع تخزّنه في donationsتزيد المخزون تلقائيً:

		donations.add(d);
		incrementStock(d.getCategory(), d.getQuantity());
	}

	public void incrementStock(String category, int qty) {//هون بضيف الحرام او صوبا زي هيك
		String cat = normalize(category);// بتحليلي الكلمه نفسهل لو دخلت كبير او صغير الحرف

		for (int i = 0; i < items.size(); i++) {//هون بشوف هل لقيت بلانكيت؟ مثلا اذا اه زيد الكميه ورجع الايتم الجديد بدل القديم
			Item it = items.get(i);
			if (normalize(it.getCategory()).equals(cat)) {
				int newQty = it.getQuantityOnHand() + qty;
				items.set(i, new Item(it.getItemId(), it.getName(), it.getCategory(), newQty));
				return;
			}
		}

		int num = items.size() + 1;
		String id;

		if (num < 10)
			id = "I00" + num;
		else if (num < 100)
			id = "I0" + num;
		else
			id = "I" + num;

		items.add(new Item(id, category, category, qty));//لو الصنف مش موجود اعمل ايتم جديد وضيفها
	}

	public boolean decrementStockIfPossible(String category, int qty) {//هاي تنستخدم وقت التوزيع.
		String cat = normalize(category);

		for (int i = 0; i < items.size(); i++) {//هاي اللي بتحميك من توزيع أكثر من الموجود.
			Item it = items.get(i);
			if (normalize(it.getCategory()).equals(cat)) {
				if (it.getQuantityOnHand() < qty)//إذا ما في ستوك كفاية 
					return false;//اعمل فولس

				int newQty = it.getQuantityOnHand() - qty;
				items.set(i, new Item(it.getItemId(), it.getName(), it.getCategory(), newQty));// في حال كان في كفايه اعمل ترو
				return true;
			}
		}
		return false;
	}

	public int getStockByCategory(String category) {//ترجعلك قديش باقي ستوك لصنف معين.
		String cat = normalize(category);

		for (Item it : items) {
			if (normalize(it.getCategory()).equals(cat)) {
				return it.getQuantityOnHand();
			}
		}
		return 0;//لو ما لقى الصنف → يرجّع 0.
	}

	public ArrayList<Item> listItems() {
		return items;
	}

	private String normalize(String category) {//يمنع أخطاء الإدخال لو دخلت كلمه بحرف صغير او هيك يكونو نفس الاشي
		if (category == null)
			return "";
		return category.trim().toLowerCase();
	}
}