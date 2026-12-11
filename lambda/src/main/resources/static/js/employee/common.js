function toggleSidebar() {

    const sidebar = document.getElementById("sidebar");
    const overlay = document.getElementById("sidebarOverlay");


	
    if (sidebar && overlay) {
		sidebar.classList.toggle("-translate-x-full");
		overlay.classList.toggle("hidden");

	
    }
	document.body.classList.toggle("overflow-hidden");
 
}
