
package com.example.cab.service;
import com.example.cab.model.DriverStatus; import com.example.cab.model.NearbyDriver;
import org.springframework.stereotype.Service;
import java.util.*; import java.util.concurrent.ConcurrentHashMap;
@Service
public class AvailabilityService{
 private final Map<String,double[]> locations=new ConcurrentHashMap<>();
 private final Map<String,DriverStatus> statuses=new ConcurrentHashMap<>();
 public void upsertLocation(String id,double lat,double lng){locations.put(id,new double[]{lat,lng});}
 public void setStatus(String id,DriverStatus s){statuses.put(id,s);} 
 public List<NearbyDriver> findNearby(double lat,double lng,int radius){
   List<NearbyDriver> list=new ArrayList<>();
   for(var e:locations.entrySet()){
     String id=e.getKey(); if(statuses.get(id)!=DriverStatus.AVAILABLE) continue;
     double[] c=e.getValue(); if(distance(lat,lng,c[0],c[1])<=radius)
       list.add(new NearbyDriver(id,c[0],c[1])); }
   return list; }
 private double distance(double a1,double o1,double a2,double o2){
   double R=6371000, dA=Math.toRadians(a2-a1), dO=Math.toRadians(o2-o1);
   double h=Math.sin(dA/2)*Math.sin(dA/2)+Math.cos(Math.toRadians(a1))*Math.cos(Math.toRadians(a2))*Math.sin(dO/2)*Math.sin(dO/2);
   return R*2*Math.atan2(Math.sqrt(h),Math.sqrt(1-h)); }
}
