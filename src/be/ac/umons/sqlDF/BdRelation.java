/**
 * Représente une table de base de données avec ses tuples et ses dépendances fonctionnelles.
 * @author Junior Lole
 */
package be.ac.umons.sqlDF;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Arrays;

import be.ac.umons.df.Df;
import be.ac.umons.df.Relation;

public class BdRelation extends Relation {
	private ArrayList<ArrayList<String>> value ;
	
	/**
	 * Constructeur de la classe BdRelation.
	 * @param names la liste contenant les noms des attributs
	 * @param name le nom de la table
	 */
	public BdRelation(ArrayList<String> names,String name) {
		super(names, name);
		value = new ArrayList<>();
	}
	
	/**
	 * Ajoute un tuple (ligne) dans la table.
	 * @param val le tuple à ajouter
	 */
	public void add(ArrayList<String> val) {
			value.add(val);
	}
	
	/**
	 * Récupère un tuple à une position donnée.
	 * @param i la position du tuple dans la table
	 * @return le tuple à la position i
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<String> gettuple(int i){
		return value.get(i);
	}
	
	/**
	 * Affiche le contenu complet de la table (nom, attributs et tuples).
	 */
	public void affiche(){
		System.out.println("name :"+name);
		System.out.println(names);
		for(ArrayList i: value) {
			System.out.println(i);
		}
		System.out.println("\n");
	}
	
	/**
	 * Récupère l'ensemble des tuples de la table.
	 * @return la liste de tous les tuples
	 */
	public ArrayList<ArrayList<String>> getvalue(){
		return value;
	}
	
	/**
	 * Récupère les valeurs de certains attributs d'un tuple spécifique.
	 * Équivalent à une projection SQL sur des colonnes spécifiques.
	 * @param a les noms des attributs à récupérer
	 * @param i la position du tuple
	 * @return une liste contenant les valeurs des attributs demandés pour le tuple i
	 */
	public ArrayList<String> get(String[] a,int i) {
		ArrayList <String>res = new ArrayList<String>();
		for(String aa : a) {
			int ind = names.indexOf(aa);
			res.add((String) value.get(i).get(ind));
		}
		return res;
	}
	
	/**
	 * Calcule l'ensemble des clés candidates de la table en tenant compte des dépendances fonctionnelles.
	 * Cette version surcharge la méthode de la classe parent pour prendre en compte les dépendances
	 * fonctionnelles réelles (avec fusion des dépendances ayant la même partie gauche).
	 * @return la liste de toutes les clés candidates
	 */
	public ArrayList<ArrayList<String>> keys(){
		ArrayList<ArrayList<String>> keys = new ArrayList<ArrayList<String>>();
		ArrayList<Boolean> bools = new ArrayList<Boolean>();
		for(int i = 0;i < df.size();i++){
			Df d = df.get(i);
			if(equaltoatt(fermetureattribut(d.getX()))) {
				ArrayList<String> al = new ArrayList<String>(Arrays.asList(d.getX()));
				bools.add(true);
			}
			else{
				bools.add(false );

			}
		}
		System.out.println(df);
		for(int i = 0;i < bools.size();i++){
			if(bools.get(i) == false){
				String[] strs = utils.addattr(names,df.get(i).getX(),realdf(df.get(i)));
				String[] ref = strs;
				while (bools.get(i) == false) {
					if (equaltoatt(fermetureattribut(ref)) == true) {
						ArrayList<String> key = new ArrayList<String>(Arrays.asList(ref));
						if (utils.redundancy(keys, key) == false) {
							keys.add(key);
						}
						bools.set(i,true);
					} else {
						strs = utils.addattr(names,strs,realdf(df.get(i)));
						ref = strs;
					}
				}

			}
		}
		ArrayList<ArrayList<String>> keys1 = new ArrayList();
		keys1.addAll(keys);
		for(ArrayList<String> array: keys1){
			for(ArrayList<String> a2: keys1){
				if( !(array.containsAll(a2) && a2.containsAll(array) )  ){

					if(a2.containsAll(array)){
						keys.remove(a2);

					}
				}
			}
		}
		return keys;
	}

	/**
	 * Fusionne toutes les dépendances fonctionnelles ayant la même partie gauche qu'une dépendance donnée.
	 * Permet d'obtenir la dépendance fonctionnelle complète pour une partie gauche donnée.
	 * @param dd la dépendance fonctionnelle de référence
	 * @return une nouvelle dépendance fonctionnelle avec la même partie gauche mais avec 
	 *         toutes les parties droites fusionnées
	 */
	public Df realdf(Df dd){
		ArrayList<String> arr = new ArrayList<>(Arrays.asList(dd.getY()));
		for(Df d: df){
			ArrayList<String> x1 = new ArrayList(Arrays.asList(dd.getX()));
			ArrayList<String> x2 = new ArrayList(Arrays.asList(d.getX()));
			if ((  x1.containsAll(x2) && x2.containsAll(x1)  ) &&   !(  dd.getY().equals(d.getY())   )){
				ArrayList<String> ar = new ArrayList(Arrays.asList(d.getY()));
				arr.addAll(ar);
			}
		}
		return new Df(dd.getX(),utils.transform(arr));
	}

}