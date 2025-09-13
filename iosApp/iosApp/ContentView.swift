import SwiftUI
import Shared

struct ContentView: View {
        
    @State var isPresented: Bool = false

    var body: some View {
        VStack(spacing: 24) {
                   Text("Please open your logs to check outputs of all button clicks")
                       .multilineTextAlignment(.center)
                   
                   Button("Check All Permissions") {
                       HealthSampleKt.sampleCheckAllPerms()
                   }
                   
                   Button("Request All Permissions") {
                       HealthSampleKt.sampleRequestAllPerms()
                   }
                   
                   Button("Write Data") {
                       HealthSampleKt.sampleWriteData()
                   }
                   
                   Button("Read Data") {
                       HealthSampleKt.sampleReadData()
                   }
               }
        
    }
}
