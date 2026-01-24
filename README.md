
# ManyPixels

To use the app one has to add the api key to the project in the 

**local.properties** file like this:

**API_KEY="Client-ID the respective key"** 

and then it can be built and used. In the app the api key will be accessed via the BuildConfig object. 

## Features of this app:
This app let's a user download images from Unsplash for a given topic.
Then an image can be viewed in Detail on a second screen. The detail image can be zoomed and moved. By doing a double tap the image gets reset. 

## Architecture:
The app uses a layered approach - per feature. That means there is a data, domain and presentation layer. 
This is reflected in the package structure. There is a package for **core** (things that more than one features would rely on) as well as a package for **search** and **detail**. 
The dependency is like:

| **presentation | -> domain <- | data** | 

So, both presentation and data can access domain, but presentation can not access data and vice versa. 
That is because in software projects the domain layer is often the most stable and we keep it therefor free from technical details as much as possible. 
Presentation (UI) and Data layers are subject to more change as implementation details can change quite often, example -> new http library in data, or new database or a change in the api. 
Also, by keeping models in each layer and using mappers to map from one to the next we minimize the impact of a change in one layer to other layers. 

For paging I have used the **paging lib 3**. The lib uses the Room db as the source of truth and exposes a flow that is then consumed by the UI. 
One specaility: Since the api returns ids as strings and the paging lib 3 can only work with Int ids I have created an IdGenerator which just increments ids for any incoming image. 
It gets reset when a new process is started. And it will replace older images with ids that have already been asigned as it starts again with 1. 

For navigation I have used **nav3** as it is the up to date version of navigation. 

## Errors
Errors are shown in the UI as a Toast on the List Screen and as a Text on the Detail Screen. This is done to show two different approaches. Because I used the paging lib 3 I had to differ from 
my regular approach a bit. That approach is visible in the Detail Screen. 

## Known issues
I did not store images on the device as I did not have time for that. 



