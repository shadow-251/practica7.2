package org.uma.ed.datastructures.graph;

import org.uma.ed.datastructures.dictionary.Dictionary;
import org.uma.ed.datastructures.dictionary.JDKHashDictionary;
import org.uma.ed.datastructures.list.JDKArrayList;
import org.uma.ed.datastructures.list.List;
import org.uma.ed.datastructures.priorityqueue.JDKPriorityQueue;
import org.uma.ed.datastructures.priorityqueue.PriorityQueue;
import org.uma.ed.datastructures.set.JDKHashSet;
import org.uma.ed.datastructures.set.Set;
import org.uma.ed.datastructures.tuple.Tuple2;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;


public class Dijkstra {
    public static <V> Dictionary<V, Integer> dijkstra(
            WeightedGraph<V, Integer> weightedGraph,
            V source){
        Dictionary<V, Integer> dijkstra=new JDKHashDictionary<>();
        Set <V> verticesOpt=JDKHashSet.of(source);

        Set <V> vertices= weightedGraph.vertices();
        vertices.delete(source);
        record Extension<V>(V source, V destination, Integer totalCost)
                implements Comparable<Extension<V>> {
            @Override
            public int compareTo(Extension<V> o) {
                if(this.totalCost<o.totalCost) return -1;
                else if(this.totalCost==o.totalCost) return 0;
                else return 1;
            }
        }
        JDKPriorityQueue<Extension<V>> extensiones=JDKPriorityQueue.empty();
        dijkstra.insert(source,0);
        V aux=source;
        while (!vertices.isEmpty()){
            for(WeightedGraph.Successor<V, Integer> verticeDestino:weightedGraph.successors(aux)){
                extensiones.enqueue(new Extension<>(aux,verticeDestino.vertex(),verticeDestino.weight()));
            }
            Extension<V> mejor=extensiones.first();
            extensiones.dequeue();
            while(verticesOpt.contains(mejor.destination)){
                mejor=extensiones.first();
                extensiones.dequeue();
            }
            aux= mejor.destination;
            verticesOpt.insert(aux);
            vertices.delete(aux);

            dijkstra.insert(aux, dijkstra.valueOfOrDefault(mejor.source,0)+mejor.totalCost);
        }
        return dijkstra;
    }

    public static <V> Dictionary<V, Tuple2<Integer, List<V>>> dijkstraPaths(
            WeightedGraph<V, Integer> weightedGraph,
            V source){
        Dictionary<V, Tuple2<Integer, List<V>>> dijkstra=new JDKHashDictionary<>();
        Set <V> verticesOpt=JDKHashSet.of(source);

        Set <V> vertices= weightedGraph.vertices();
        vertices.delete(source);
        record Extension<V>(V source, V destination, Integer totalCost, List<V>
        path)
                implements Comparable<Extension<V>> {

            @Override
            public int compareTo(Extension<V> o) {
                if(this.totalCost<o.totalCost) return -1;
                else if(this.totalCost==o.totalCost) return 0;
                else return 1;
            }
        }
        JDKPriorityQueue<Extension<V>> extensiones=JDKPriorityQueue.empty();
        dijkstra.insert(source,new Tuple2<>(0, JDKArrayList.of(source)));
        V aux=source;
        while (!vertices.isEmpty()){
            for(WeightedGraph.Successor<V, Integer> verticeDestino:weightedGraph.successors(aux)){
                List<V> listaCamino=JDKArrayList.copyOf(dijkstra.valueOf(aux)._2());
                listaCamino.append(verticeDestino.vertex());
                extensiones.enqueue(new Extension<>(aux,verticeDestino.vertex(),verticeDestino.weight(),listaCamino));
            }
            Extension<V> mejor=extensiones.first();
            extensiones.dequeue();
            while(verticesOpt.contains(mejor.destination)){
                mejor=extensiones.first();
                extensiones.dequeue();
            }
            aux= mejor.destination;
            verticesOpt.insert(aux);
            vertices.delete(aux);
            dijkstra.insert(aux, new Tuple2<>(dijkstra.valueOf(mejor.source)._1()+ mejor.totalCost, mejor.path));
        }
        return dijkstra;
    }
}
