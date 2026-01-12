package be.ac.umons.df;

import java.util.ArrayList;

/**
 * Représente une dépendance fonctionnelle X -> Y.
 * @author Junior Lole-
 */
public class Df {
	private String[] X;
	private String[] Y;
	
	/**
	 * Constructeur pour une dépendance fonctionnelle avec un seul attribut de chaque côté.
	 * @param x l'attribut de la partie gauche
	 * @param y l'attribut de la partie droite
	 */
	public Df(String x,String y) {
		X = new String[1];
		X[0] = x;
		Y = new String[1];
		Y[0] = y;
	}
	
	/**
	 * Constructeur pour une dépendance fonctionnelle avec plusieurs attributs de chaque côté.
	 * @param x la partie gauche (ensemble d'attributs)
	 * @param y la partie droite (ensemble d'attributs)
	 */
	public Df(String[] x, String[] y) {
		X = x;
		Y = y;
	}
	
	/**
	 * Constructeur pour une dépendance fonctionnelle avec un seul attribut à gauche et plusieurs à droite.
	 * @param x l'attribut de la partie gauche
	 * @param y la partie droite (ensemble d'attributs)
	 */
	public Df(String x, String[] y) {
		X = new String[1];
		X[0] = x;
		Y = y;
	}
	
	/**
	 * Constructeur pour une dépendance fonctionnelle avec plusieurs attributs à gauche et un seul à droite.
	 * @param x la partie gauche (ensemble d'attributs)
	 * @param y l'attribut de la partie droite
	 */
	public Df(String[] x, String y) {
		X = x;
		Y = new String[1];
		Y[0] = y;
	}
	
	/**
	 * Récupère la partie gauche de la dépendance fonctionnelle.
	 * @return X, la partie gauche
	 */
	public String[] getX() {
		return X;
	}
	
	/**
	 * Récupère la partie droite de la dépendance fonctionnelle.
	 * @return Y, la partie droite
	 */
	public String[] getY() {
		return Y;
	}
	
	/**
	 * Retourne une représentation textuelle de la dépendance fonctionnelle sous la forme "X1,X2 -> Y1,Y2".
	 * @return la dépendance fonctionnelle sous forme de chaîne de caractères
	 */
	public String toString() {
		String x = "";
		String y = "";
		for(int i = 0;i < X.length;i++) {
			if(i == X.length - 1) {
				x = x+X[i];
			}
			else {
				x = x+X[i]+",";
			} 
		}
		for(int i = 0;i < Y.length;i++) {
			if(i == Y.length - 1) {
				y = y+Y[i];
			}
			else {
				y = y+Y[i]+",";
			} 
		}
		return (x +" -> "+ y);
	}
	
	/**
	 * Décompose la partie droite Y en différentes partitions pour tester les conséquences logiques.
	 * Par exemple, si Y = {A, B, C}, cette méthode génère différentes combinaisons de sous-ensembles.
	 * @return une liste contenant les différentes décompositions possibles de Y
	 */
	public ArrayList<String[]> decompoY(){
		ArrayList<String[]> decomp = new ArrayList<>();
		for(int i = 0;i < Y.length;i++) {
			String[] st = new String[i+1];
			for(int a = 0;a<st.length - 1;a++) {
				st[a] = Y[a];
			}
			for(int j = i+1;j <Y.length;j++ ) {
				st[st.length-1] = Y[j];
				decomp.add(st);
			}
		}
		return decomp;
	}
	
}