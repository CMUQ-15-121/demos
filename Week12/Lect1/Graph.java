import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Graph {
	private HashMap<String, Vertex> vertices = new HashMap<String, Vertex>();

	public Graph() {
		
	}
	/**
	 * Construct a graph based on a file.
	 * 
	 * @param filename The name of the file containing the graph
	 */
	public Graph(String filename) {
		
		FileReader fr = null;
		
		try {
			fr= new FileReader(filename);
		}catch(FileNotFoundException fnf) {
			System.out.println(fnf);		
		}
		
		
		Scanner inp = new Scanner(fr);
		while(inp.hasNextLine()) {
			
			String line = inp.nextLine();
			String[] vals= line.split(",");//src, dst, cost (strings)
			
			int cost = Integer.parseInt(vals[2]);

			if(!vertices.containsKey(vals[0])) {//src
				Vertex src = new Vertex(vals[0]);
				vertices.put(vals[0], src);
			}
				
			if(!vertices.containsKey(vals[1])) {//dst
				Vertex dst = new Vertex(vals[1]);
				vertices.put(vals[1], dst);
			}

			
			Vertex src = vertices.get(vals[0]);//src
			Vertex dst = vertices.get(vals[1]);//dst

			src.addEdge(dst, cost);
			dst.addEdge(src, cost);
		}

	}

//	/**
//	 * Add a vertex to this graph.
//	 * 
//	 * @param name The name of the vertex to add
//	 */
//	public void addVertex(String name) {
//
//	}
//
//	/**
//	 * Add an edge to this graph
//	 * 
//	 * @param src  The src vertex
//	 * @param dst  The dst vertex
//	 * @param cost The weight
//	 */
//	public void addEdge(String src, String dst, int cost) {
//		Vertex srcV = this.vertices.get(src);
//		Vertex dstV = this.vertices.get(dst);
//		srcV.addEdge(dstV, cost);
//	}

	/**
	 * Use Prim's algorithm to find a minimum spanning tree for the current graph.
	 * Then create and return a new graph containing only those edges.
	 * 
	 * @return A graph of the MST for the current graph.
	 */
	public Graph Prims() {
		
		HashSet<String> verticiesMST = new HashSet<String>();
		ArrayList<Edge> edgesMST= new ArrayList<Edge>();
		
		PriorityQueue<Edge> edges = new PriorityQueue<Edge>();
		
		//random vertex
		Vertex rand = null;
		for(String key: this.vertices.keySet()) {
			rand= this.vertices.get(key);
			break;
		}
		
		//put it in the MST
		verticiesMST.add(rand.getName());
		
		//add all of its edges to PQ
		for(Edge e: rand.getEdges()) {
			edges.add(e);
		}
		
		//as long as not all Vs are in my MST
		while(verticiesMST.size() < vertices.size()) {
			
			//get min edge
			Edge min= edges.poll();
			
			//check if it brings a new node
			String dst = min.getDst().getName();
			
			if(verticiesMST.contains(dst)) {
				continue;
			}
			
			//add edge MST
			edgesMST.add(min);
			
			//add dst (new node) to MST
			verticiesMST.add(dst);
			
			//add all its outgoing edges to the PQ
			Vertex dstV= this.vertices.get(dst);
			
			for(Edge e: dstV.getEdges()) {
				edges.add(e);
			}
		}
		
		
		Graph MST= new Graph();
		
		//add all MST verticies
		for(String v: verticiesMST) {
			MST.vertices.put(v, new Vertex(v));
		}
		
		for(Edge e: edgesMST) { //src -> dst
			
			Vertex src=  MST.vertices.get(e.getSrc().getName());
			Vertex dst= MST.vertices.get(e.getDst().getName());
			
			src.addEdge(dst, e.getCost());
			dst.addEdge(src, e.getCost());
		}
		
		
		return MST;
	}

	public void printGraph() {
		for (String vertexName : this.vertices.keySet()) {
			System.out.println(vertexName);
			Vertex tmp = this.vertices.get(vertexName);
			for (Edge e : tmp.getEdges()) {
				System.out.println("\t" + e); //toString
			}
		}
	}

	public static void main(String[] args) {
		Graph g = new Graph("graph_example1");
		System.out.println(g.vertices);
		g.printGraph();
		System.out.println("----");
		Graph mst = g.Prims();
		mst.printGraph();
	}
}
