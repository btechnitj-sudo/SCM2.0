console.log("contact.js loaded")

const baseURL="http://localhost:8080";

const viewContactModal=document.getElementById("view_contact_modal");

const options = {
    placement: 'bottom-right',
    backdrop: 'dynamic',
    backdropClasses:
        'bg-gray-900/50 dark:bg-gray-900/80 fixed inset-0 z-40',
    closable: true,
    onHide: () => {
        console.log('modal is hidden');
    },
    onShow: () => {
        console.log('modal is shown');
    },
    onToggle: () => {
        console.log('modal has been toggled');
    },
};

// instance options object
const instanceOptions = {
  id: 'view_contact_modal',
  override: true
};

const contactModal = new Modal(viewContactModal, options, instanceOptions);

function openContactModal() {
    contactModal.show();
}

function closeContactModal() {
    contactModal.hide();
}

async function loadContactData(id) {

    console.log(id);

try{
    const data= await (
        await fetch(`${baseURL}/api/contact/${id}`)
).json();
    console.log(data);
      

    document.querySelector('#contact_image').src=data.picture;
    document.querySelector('#contact_name').innerHTML=data.name;
    document.querySelector('#contact_email').innerHTML=data.email;
    document.querySelector('#contact_phone').innerHTML=data.phoneNumber;
    document.querySelector('#contact_description').innerHTML=data.description;
    document.querySelector('#contact_linkedin').innerHTML=data.linkedInLink;
    document.querySelector('#contact_link').innerHTML=data.websiteLink
    
    openContactModal();
    
}catch(error){
    console.log(error);
}


  

    }

    //delete contact
    async function deleteContact(id){
Swal.fire({
  title: "Do you want to delete this contact?",
  showCancelButton: true,
  confirmButtonText: "Delete",
  icon: "warning",
  

}).then((result) => {
  /* Read more about isConfirmed, isDenied below */
  if (result.isConfirmed){ 
    const url = `${baseURL}/user/contact/delete/${id}`;

    window.location.replace(url);
    
    
    // Swal.fire("Deleted!", "", "success");
}
  else if (result.isDenied) Swal.fire("Changes are not saved", "", "info");
});
    }

    
    

