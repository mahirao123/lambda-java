function toggleSidebar() {

    const sidebar = document.getElementById("editorSidebar");
    const overlay = document.getElementById("editorSidebarOverlay");
	
    const hrSidebar = document.getElementById("hrSidebar");
    const hrOverlay = document.getElementById("hrSidebarOverlay");

    if (hrSidebar && hrOverlay) {
		hrSidebar.classList.toggle("-translate-x-full");
		hrOverlay.classList.toggle("hidden");

		
    }
	
    if (sidebar && overlay) {
		sidebar.classList.toggle("-translate-x-full");
		overlay.classList.toggle("hidden");

	
    }
	document.body.classList.toggle("overflow-hidden");
 
}
