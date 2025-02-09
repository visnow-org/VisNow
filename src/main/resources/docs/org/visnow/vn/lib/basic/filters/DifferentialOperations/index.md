# Module: Differential Operations

---

Differential operations (gradient, rot, div) computed for regular field by central differences. Time derivatives for both regular and irregular fields


![module_box](images/module_image_org.visnow.vn.lib.basic.filters.DifferentialOperations.png)


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <span class="vnfield">VNField</span> |  | [Large] Regular Field <br>Field with time frames <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outRegularField | <span class="vnregularfield">VNRegularField</span> |  | Regular Field <br> |
| outIrregularField | <span class="vnirregularfield">VNIrregularField</span> |  | Irregular Field <br> |
| outPointField | <span class="vnpointfield">VNPointField</span> |  | Point Field <br> |
| outObj | <span class="vngeometryobject">VNGeometryObject</span> |  |  |


---

