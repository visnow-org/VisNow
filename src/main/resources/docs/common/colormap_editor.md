# Colormap editor  

---

The colormap editor is raised if the user chooses *Edit \-\> Colormap Editor* in the menu bar.

![](images/colormap_editor_image1.jpg)

The colormap editor enables the user to design his or her own colormaps. It lists all predefined and user defined colormaps. 

The colormap slider at the bottom of the colormap editor shows the exact structure of a chosen colormap. The slider enables the edition of user defined colormaps.

![](images/colormap_editor_image2.jpg)

The menu on the right hand side of the colormap editor contains the following options:

* **new**: starts the design process of a new colormap    
* **export**: exports a chosen colormap to file  
* **rename**: renames a chosen colormap  
* **duplicate**: duplicates a chosen colormap  
* **delete**: deletes a chosen user defined colormap  
* **import**: imports a colormap from file  
* **reset**: resets a chosen colormap to its original parameters

---

**The structure of a 1D colormap**

A colormap consists of a series of control points at chosen positions with dedicated colors. In between control points the color values are approximated linearly.   

---

**Designing a colormap**

Start to build a new colormap by:

* duplicating an existent colormap or  
* choosing the option new.

The second way raises a dialog window for the new colormap name. In both cases the new colormap is listed at the very bottom of the colormap list. 

Choose the new/duplicated colormap from the list. In order to set appropriate control points, double click the left mouse button at the left or right endpoint marker of the color slider. The duplicated marker can be dragged to an appropriate position of the slider. The number in the marker determines the position of the marker in a scale from 0 to 100\.  
Right mouse click at the marker raises the color editor. Choose a color from the available tabs: *Swatches*, *HSV*, *HSL*, *RGB* and *CMYK*.  
In order to delete a marker drag it away from the slider using the left mouse button. 