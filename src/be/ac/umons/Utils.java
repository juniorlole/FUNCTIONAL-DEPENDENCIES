package be.ac.umons;

import be.ac.umons.df.Df;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Classe utilitaire pour faciliter diverses opérations sur les relations et les dépendances fonctionnelles.
 * @author Junior Lole
 */
public class Utils {
    public Utils(){

    }

    /**
     * Ajoute un attribut de la source qui n'est ni dans d ni dans la partie droite de la dépendance fonctionnelle.
     * @param src la liste source contenant les attributs disponibles
     * @param d le tableau d'attributs actuels
     * @param df la dépendance fonctionnelle à considérer
     * @return un nouveau tableau contenant les attributs de d plus un attribut supplémentaire de src
     */
    public  String[] addattr(ArrayList<String> src, String[] d, Df df){
        ArrayList<String> al = new ArrayList<String>(Arrays.asList(d));
        ArrayList<String> ali = new ArrayList<String>(Arrays.asList(df.getY()));
        boolean bool = false;
        int i = 0;
        while (bool == false){
            if(al.contains(src.get(i)) == false && ali.contains(src.get(i)) == false ){
                al.add(src.get(i));
                bool = true;
            }
            else{
                i++;
            }
        }
        String[] res =transform(al);
        return res;
    }
    
    /**
     * Vérifie si une clé est redondante par rapport aux clés existantes.
     * Si une clé existante contient complètement la nouvelle clé, remplace l'ancienne par la nouvelle.
     * @param keys la liste des clés existantes
     * @param key la clé à vérifier
     * @return true si une redondance a été trouvée et traitée, false sinon
     */
    public boolean redundancy(ArrayList<ArrayList<String>> keys, ArrayList<String> key){
        boolean bool = false;
        int i = 0;
        while (bool == false && i < keys.size()) {
            if(keys.size() !=0) {
                if (keys.get(i).containsAll(key) == true) {
                    keys.set(i, key);
                    bool = true;
                } else {
                    i++;
                }
            }
            else{
                break;
            }
        }
        return bool;
    }
    
    /**
     * Transforme une ArrayList de String en tableau de String.
     * @param arr l'ArrayList à transformer
     * @return un tableau contenant les mêmes éléments que l'ArrayList
     */
    public static String[] transform(ArrayList<String> arr){
        String[] a = new String[arr.size()];
        for (int i = 0; i < a.length;i++){
            a[i]  = arr.get(i);
        }
        return a;
    }
}