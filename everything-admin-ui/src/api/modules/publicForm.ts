import publicRequest from '@/api/public'

export const publicFormApi = {
  getByKey(formKey: string) {
    return publicRequest.get(`/system/form/definition/key/${formKey}`)
  },

  submit(data: { formId: number; dataJson: string }) {
    return publicRequest.post('/system/form/data/public', data)
  }
}
