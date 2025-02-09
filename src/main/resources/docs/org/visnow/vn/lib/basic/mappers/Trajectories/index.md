# Module: Trajectories

---

Traces geometry trjectories in timeframe fields.


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.Trajectories.png)


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <span class="vnfield">VNField</span> |  | Field with time frames <br>scalar component<br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| trajectoriesField | <span class="vnirregularfield">VNIrregularField</span> |  |  |
| mappedTrajectoriesField | <span class="vnregularfield">VNRegularField</span> |  |  |
| outObj | <span class="vngeometryobject">VNGeometryObject</span> | complete animated geometry |  |


---

### **Description**

The module generates trajectories for scalar time dependent field data.  

---

### **Input data**

At input is a field with a scalar time dependent data component.  

---

### **Output data**

At output there is a field of line cells \- the trajectories, a projection of the trajectories and a geometry object.  

---

### **Computation parameters**  

![](images/image2.png)

The **frame range** slider defines the maximum time step for which trajectories are created.

---

### **Presentation parameters**

Presentation parameters are described in the common interfaces section under the Presentation Panel entry.

---

### **Example**  

![](images/image3.png)

Choose the **test points flow** module from test objects library and **trajectories** from 3D field mappers and connect all modules. In test points flow UI choose particle numbers *20* and time frame numbers *200*.

![](images/image1.png)


