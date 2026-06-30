package org.cel;

import java.util.ArrayList;
import java.util.Calendar;

public class QuotaPolicy {

	public boolean withinQuota(String householdId, String category, int qty, String date,
			IssuanceService issuanceService, Household household) {

		if (qty <= 0)//ما في توزيع صفر أو سالب
			return false;

		String cat = normalize(category);//يوحّد الاسم
		ArrayList<Issuance> history = issuanceService.getIssuancesByHousehold(householdId);//كل شي الأسرة أخدته قبل

		if (cat.equals("blanket")) {//نشوف شو أخد آخر 30 يوم
			int used = usedInLastDays(history, "blanket", date, 30);
			return (used + qty) <= 2;//لو مع الجديد تجاوز 2 → ممنوع
		}

		if (cat.equals("hygiene kit")) {
			int used = usedInLastDays(history, "hygiene kit", date, 30);
			return (used + qty) <= 1;//وحدة واحدة كل 30 يوم
		}

		if (cat.equals("heater")) {
			if (!isWinter(date))//إذا مش شتاء → ممنوع فورًا
				return false;
			int used = usedInWinterSeason(history, "heater", date);
			return (used + qty) <= 1;//دفاية وحدة لكل موسم شتاء
		}

		if (cat.equals("baby supply")) {
			if (household == null || !household.getHasInfant())
				return false;//ما في رضيع؟ ممنوع

			int used = usedInSameMonth(history, "baby supply", date);
			return (used + qty) <= 30;//30 بالشهر
		}

		return true;
	}
	/*شو معناها؟

householdId → مين بده ياخد

category → شو بده

qty → قديش

date → متى

issuanceService → شو أخد قبل

household → معلومات الأسرة (عشان baby)

وترجع:

true → مسموح

false →ممنوع
*/

	private String normalize(String category) {
		if (category == null)
			return "";
		String k = category.trim().toLowerCase();

		if (k.equals("blanket"))
			return "blanket";
		if (k.equals("hygiene kit") || k.equals("hygienekit"))
			return "hygiene kit";
		if (k.equals("heater"))
			return "heater";
		if (k.equals("baby supply") || k.equals("babysupply"))
			return "baby supply";

		return k;
	}

	private int usedInLastDays(ArrayList<Issuance> history, String cat, String date, int days) {//“قديش أخد خلال آخر X أيام؟”

		int sum = 0;
		for (Issuance is : history) {
			if (!normalize(is.getCategory()).equals(cat))
				continue;

			int diff = daysBetween(is.getDate(), date);//تحسب فرق الأيام بين تاريخين.
			if (diff >= 0 && diff <= days) {
				sum += is.getQuantity();
			}
		}
		return sum;
	}

	private int usedInSameMonth(ArrayList<Issuance> history, String cat, String date) {//“قديش أخد بنفس الشهر؟

		int sum = 0;
		int[] d = parse(date);

		for (Issuance is : history) {
			if (!normalize(is.getCategory()).equals(cat))
				continue;

			int[] x = parse(is.getDate());
			if (x[0] == d[0] && x[1] == d[1]) {
				sum += is.getQuantity();
			}
		}
		return sum;
	}

	private boolean isWinter(String date) {//شهر الشتاء من 10-3
		int m = parse(date)[1];
		return (m == 10 || m == 11 || m == 12 || m == 1 || m == 2 || m == 3);
	}

	private int usedInWinterSeason(ArrayList<Issuance> history, String cat, String date) {//“قديش أخد بنفس موسم الشتاء؟”

		int sum = 0;
		int season = winterSeasonYear(date);

		for (Issuance is : history) {
			if (!normalize(is.getCategory()).equals(cat))
				continue;
			if (!isWinter(is.getDate()))
				continue;

			if (winterSeasonYear(is.getDate()) == season) {
				sum += is.getQuantity();
			}
		}
		return sum;
	}

	private int winterSeasonYear(String date) {//هاي بتحدد سنة موسم الشتاء.
		int[] d = parse(date);
		return (d[1] >= 10) ? d[0] : d[0] - 1;
	}
	/*كيف بتحسب؟

إذا الشهر 10 أو 11 أو 12
→ الشتاء تبع نفس السنة

إذا الشهر 1 أو 2 أو 3
→ الشتاء تبع السنة اللي قبل*/

	private int daysBetween(String from, String to) {//تحسب عدد الأيام بين تاريخين.
		Calendar c1 = toCalendar(from);
		Calendar c2 = toCalendar(to);
                                                   //عشان نعرف هل التوزيع صار آخر 30 يوم ولا لا.
		long diff = c2.getTimeInMillis() - c1.getTimeInMillis();
		return (int) (diff / (1000L * 60 * 60 * 24));
	}

	private Calendar toCalendar(String date) {//عشان نقدر نحسب فرق الأيام.
		int[] d = parse(date);
		Calendar c = Calendar.getInstance();
		c.set(d[0], d[1] - 1, d[2], 0, 0, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c;
	}

	private int[] parse(String date) {//تفكّ التاريخ من String لأرقام.
		String[] p = date.trim().split("-");
		return new int[] { Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]) };
	}
}